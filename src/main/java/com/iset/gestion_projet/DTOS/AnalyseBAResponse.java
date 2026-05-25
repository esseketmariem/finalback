package com.iset.gestion_projet.DTOS;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Réponse complète de l'analyse BA :
 * - Synthèse IA du ticket
 * - Liste des sous-tickets créés (un par système)
 */
@Data
@Builder
public class AnalyseBAResponse {

    private Long ticketId;
    private String titreTicket;

    /** Synthèse globale produite par Llama 3.2 */
    private String syntheseIA;

    /** Sous-tickets générés (un par système impacté) */
    private List<SousTicketResponse> sousTickets;

    /** Nombre de systèmes impactés */
    private int nbSystemes;
}