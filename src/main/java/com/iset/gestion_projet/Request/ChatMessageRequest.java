package com.iset.gestion_projet.Request;

import lombok.Data;

@Data
public class ChatMessageRequest {
    private Long senderId;
    private String senderNom;
    private String senderPrenom;
    private String senderRole;
    private String content;
}