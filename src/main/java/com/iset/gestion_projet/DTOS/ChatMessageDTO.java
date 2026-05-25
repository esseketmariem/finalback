package com.iset.gestion_projet.DTOS;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iset.gestion_projet.entity.ChatMessage;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    private Long id;
    private Long ticketId;
    private Long senderId;
    private String senderNom;
    private String senderPrenom;
    private String senderRole;
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime sentAt;

    public ChatMessageDTO(ChatMessage msg) {
        this.id           = msg.getId();
        this.ticketId     = msg.getTicketId();
        this.senderId     = msg.getSenderId();
        this.senderNom    = msg.getSenderNom();
        this.senderPrenom = msg.getSenderPrenom();
        this.senderRole   = msg.getSenderRole();
        this.content      = msg.getContent();
        this.sentAt       = msg.getSentAt();
    }
}