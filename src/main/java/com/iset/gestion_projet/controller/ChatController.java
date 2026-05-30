package com.iset.gestion_projet.controller;

import com.iset.gestion_projet.DTOS.ChatMessageDTO;
import com.iset.gestion_projet.DTOS.NotificationDTO;
import com.iset.gestion_projet.Request.ChatMessageRequest;
import com.iset.gestion_projet.entity.ChatMessage;
import com.iset.gestion_projet.entity.Role;
import com.iset.gestion_projet.entity.Ticket;
import com.iset.gestion_projet.repository.ChatMessageRepository;
import com.iset.gestion_projet.repository.TicketRepository;
import com.iset.gestion_projet.repository.UserRepository;
import com.iset.gestion_projet.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatMessageRepository chatRepository;
    private final TicketRepository      ticketRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService   notificationService;
    private final UserRepository        userRepository;

    @MessageMapping("/chat/{ticketId}")
    public void sendMessage(@DestinationVariable Long ticketId,
                            @Payload ChatMessageRequest request) {

        // ── Save message ──────────────────────────────────────────────────
        ChatMessage msg = ChatMessage.builder()
                .ticketId(ticketId)
                .senderId(request.getSenderId())
                .senderNom(request.getSenderNom())
                .senderPrenom(request.getSenderPrenom())
                .senderRole(request.getSenderRole())
                .content(request.getContent())
                .build();

        chatRepository.save(msg);

        // ── Broadcast message to chat subscribers ─────────────────────────
        messagingTemplate.convertAndSend("/topic/chat/" + ticketId, new ChatMessageDTO(msg));

        // ── Send notification to the other party ──────────────────────────
        ticketRepository.findByIdWithUser(ticketId).ifPresent(ticket -> {
            List<Long> recipients = resolveRecipients(ticket, request.getSenderId());

            if (recipients.isEmpty()) {
                System.out.println("⚠️ No recipient for chat on ticket " + ticketId
                        + " | sender=" + request.getSenderId()
                        + " | createdBy=" + (ticket.getCreatedBy() != null ? ticket.getCreatedBy().getId() : "null")
                        + " | assignedBaId=" + ticket.getAssignedBaId());
                return;
            }

            String preview = request.getContent().length() > 80
                    ? request.getContent().substring(0, 80) + "…"
                    : request.getContent();

            NotificationDTO notif = NotificationDTO.builder()
                    .type("CHAT")
                    .ticketId(ticketId)
                    .ticketTitre(ticket.getTitre())
                    .fromNom(request.getSenderNom())
                    .fromPrenom(request.getSenderPrenom())
                    .fromRole(request.getSenderRole())
                    .preview(preview)
                    .sentAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();

            for (Long recipientId : recipients) {
                notificationService.notifyUser(recipientId, notif);
                System.out.println("✅ CHAT notif sent to userId=" + recipientId);
            }
        });
    }

    // ── REST: message history ─────────────────────────────────────────────
    @GetMapping("/api/chat/{ticketId}/messages")
    public List<ChatMessageDTO> getHistory(@PathVariable Long ticketId) {
        return chatRepository.findByTicketIdOrderBySentAtAsc(ticketId)
                .stream()
                .map(ChatMessageDTO::new)
                .collect(Collectors.toList());
    }

    // ── REST: delete a message ────────────────────────────────────────────
    @DeleteMapping("/api/chat/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        chatRepository.deleteById(messageId);
        return ResponseEntity.noContent().build();
    }

    // ── Resolve all recipients except the sender ──────────────────────────
    private List<Long> resolveRecipients(Ticket ticket, Long senderId) {
        List<Long> candidates = new ArrayList<>();

        // Toujours inclure le créateur du ticket (METIER)
        if (ticket.getCreatedBy() != null) {
            candidates.add(ticket.getCreatedBy().getId());
        }

        // Toujours inclure le BA assigné
        if (ticket.getAssignedBaId() != null) {
            candidates.add(ticket.getAssignedBaId());
        }

        // Toujours inclure tous les ADMINs
        userRepository.findByRole(Role.ADMIN)
                .forEach(admin -> candidates.add(admin.getId()));

        // Ne jamais notifier le sender lui-même
        candidates.removeIf(id -> id.equals(senderId));

        // Dédoublonner
        return candidates.stream().distinct().collect(Collectors.toList());
    }
}