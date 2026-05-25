package com.iset.gestion_projet.DTOS;

import lombok.Data;
import java.util.List;

@Data
public class AnalyseBARequest {
    private Long         ticketId;
    private List<String> systemesImpactes;
    private String       commentaireBA;
    private Long         baId;           // ← ADD THIS
}