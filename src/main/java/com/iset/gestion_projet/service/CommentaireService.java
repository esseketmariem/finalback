package com.iset.gestion_projet.service;

import com.iset.gestion_projet.DTOS.CommentaireRequest;
import com.iset.gestion_projet.DTOS.CommentaireResponse;
import com.iset.gestion_projet.entity.Commentaire;
import com.iset.gestion_projet.entity.Role;
import com.iset.gestion_projet.entity.Ticket;
import com.iset.gestion_projet.entity.User;
import com.iset.gestion_projet.repository.CommentaireRepository;
import com.iset.gestion_projet.repository.TicketRepository;
import com.iset.gestion_projet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentaireService {

    private final CommentaireRepository commentaireRepository;
    private final TicketRepository      ticketRepository;
    private final UserRepository        userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // ✅ ADD COMMENT
    @Transactional   // ← fixes LazyInitializationException on ticket.getCreatedBy()
    public CommentaireResponse addComment(Long ticketId, CommentaireRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        User author = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.getUserId()));

        Commentaire commentaire = Commentaire.builder()
                .commentaire(request.getCommentaire())
                .ticket(ticket)
                .user(author)
                .build();

        Commentaire saved = commentaireRepository.save(commentaire);

        // Wrapped in try-catch so a notification failure never breaks the save
        try {
            sendCommentNotification(ticket, author, request.getCommentaire());
        } catch (Exception e) {
            System.err.println("⚠️ Comment notification failed: " + e.getMessage());
        }

        return mapToResponse(saved);
    }

    // ── Notification helper ───────────────────────────────────────────────
    private void sendCommentNotification(Ticket ticket, User author, String content) {
        Map<String, Object> notif = new HashMap<>();
        notif.put("type",        "COMMENT");
        notif.put("ticketId",    ticket.getId());
        notif.put("ticketTitre", ticket.getTitre());
        notif.put("fromNom",     author.getNom());
        notif.put("fromPrenom",  author.getPrenom());
        notif.put("fromRole",    author.getRole() != null ? author.getRole().toString() : "");
        notif.put("preview",     content.length() > 80 ? content.substring(0, 80) + "…" : content);
        notif.put("sentAt",      LocalDateTime.now().toString());

        List<Long> recipients = new ArrayList<>();

        // Always notify the ticket creator
        if (ticket.getCreatedBy() != null) {
            recipients.add(ticket.getCreatedBy().getId());
        }

        // Notify assigned BA if set, otherwise notify all Business Analysts
        if (ticket.getAssignedBaId() != null) {
            recipients.add(ticket.getAssignedBaId());
        } else {
            userRepository.findByRole(Role.BUSINESS_ANALYST)
                    .forEach(ba -> recipients.add(ba.getId()));
        }

        // Never notify the person who wrote the comment
        recipients.removeIf(id -> id.equals(author.getId()));

        recipients.stream().distinct().forEach(recipientId -> {
            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + recipientId, notif
            );
            System.out.println("✅ COMMENT notif sent to userId=" + recipientId);
        });
    }

    // ✅ GET ALL
    public List<CommentaireResponse> getAll() {
        return commentaireRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ✅ GET BY TICKET ID
    public List<CommentaireResponse> getByTicket(Long ticketId) {
        return commentaireRepository.findByTicketId(ticketId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ✅ DELETE
    public void delete(Long id) {
        if (!commentaireRepository.existsById(id)) {
            throw new RuntimeException("Commentaire not found: " + id);
        }
        commentaireRepository.deleteById(id);
    }

    // ✅ UPDATE
    public CommentaireResponse update(Long id, CommentaireRequest request) {
        Commentaire commentaire = commentaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commentaire not found: " + id));

        commentaire.setCommentaire(request.getCommentaire());

        return mapToResponse(commentaireRepository.save(commentaire));
    }

    // 🔁 MAPPING ENTITY → DTO
    private CommentaireResponse mapToResponse(Commentaire c) {
        return CommentaireResponse.builder()
                .id(c.getId())
                .commentaire(c.getCommentaire())
                .ticketId(c.getTicket().getId())
                .userId(c.getUser() != null ? c.getUser().getId() : null)
                .nomAuteur(c.getUser() != null ? c.getUser().getNom() + " " + c.getUser().getPrenom() : "Inconnu")
                .build();
    }
}