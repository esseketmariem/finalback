package com.iset.gestion_projet.DTOS;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MantisTicketDTO {
    private String summary;
    private String description;
    private String categorie;
    private String priorite;   // "normal", "high", "urgent"
    private String severite;   // "minor", "major", "critical"
    private Long projectId;
}