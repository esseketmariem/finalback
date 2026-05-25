package com.iset.gestion_projet.DTOS;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SousTicketResponse {
    private Long   id;
    private String systeme;
    private String titre;
    private String resumeTechnique;
    private String prioriteEstimee;
    private Long   ticketParentId;
    private String ticketTitre;       // ← pour la note Mantis

    // Traçabilité Mantis
    private String  mantisIssueId;
    private String  mantisUrl;
    private Boolean envoyeSurMantis;
}