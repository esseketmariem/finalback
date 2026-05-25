package com.iset.gestion_projet.DTOS;

import lombok.*;
// Needs to look roughly like this:
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private String type;
    private Long   ticketId;
    private String ticketTitre;
    private String fromNom;
    private String fromPrenom;
    private String fromRole;
    private String preview;
    private String sentAt;
}