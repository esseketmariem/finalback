package com.iset.gestion_projet.controller;

import com.iset.gestion_projet.DTOS.AnalyseBARequest;
import com.iset.gestion_projet.DTOS.AnalyseBAResponse;
import com.iset.gestion_projet.DTOS.SousTicketResponse;
import com.iset.gestion_projet.service.AnalyseBAService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST pour la partie Business Analyst.
 *
 * Endpoints :
 *   POST /api/ba/analyser              → Analyse + génération des sous-tickets
 *   GET  /api/ba/analyser/{ticketId}   → Récupère l'analyse existante (sans relancer Llama)
 *   GET  /api/ba/sous-tickets/{id}     → Liste des sous-tickets d'un ticket
 */
@Slf4j
@RestController
@RequestMapping("/api/ba")
@RequiredArgsConstructor
public class AnalyseBAController {

    private final AnalyseBAService analyseBAService;

    /**
     * Lance l'analyse Llama 3.2 et génère automatiquement les sous-tickets.
     *
     * POST /api/ba/analyser
     * Body :
     * {
     *   "ticketId": 5,
     *   "systemesImpactes": ["ERP", "CRM"],
     *   "commentaireBA": "Ticket prioritaire"
     * }
     */
    @PostMapping("/analyser")
    public ResponseEntity<?> analyser(@RequestBody AnalyseBARequest request) {

        if (request.getTicketId() == null) {
            return ResponseEntity.badRequest().body("ticketId est obligatoire.");
        }
        if (request.getSystemesImpactes() == null || request.getSystemesImpactes().isEmpty()) {
            return ResponseEntity.badRequest().body("Sélectionnez au moins un système impacté.");
        }

        try {
            log.info("[AnalyseBA] Requête d'analyse — ticket #{}, systèmes : {}",
                    request.getTicketId(), request.getSystemesImpactes());

            AnalyseBAResponse response = analyseBAService.analyserEtGenererSousTickets(request);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("[AnalyseBA] Erreur : {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    /**
     * Récupère l'analyse existante d'un ticket SANS relancer Llama.
     * Retourne 404 si aucune analyse n'a encore été effectuée.
     *
     * GET /api/ba/analyser/{ticketId}
     */
    @GetMapping("/analyser/{ticketId}")
    public ResponseEntity<?> getAnalyse(@PathVariable Long ticketId) {
        try {
            log.info("[AnalyseBA] Récupération analyse existante — ticket #{}", ticketId);

            AnalyseBAResponse response = analyseBAService.getAnalyseByTicket(ticketId);

            if (response == null) {
                return ResponseEntity.notFound().build(); // 404 → pas encore analysé
            }

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("[AnalyseBA] Erreur récupération : {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère tous les sous-tickets générés pour un ticket donné.
     *
     * GET /api/ba/sous-tickets/{ticketId}
     */
    @GetMapping("/sous-tickets/{ticketId}")
    public ResponseEntity<List<SousTicketResponse>> getSousTickets(
            @PathVariable Long ticketId) {

        List<SousTicketResponse> result = analyseBAService.getSousTicketsByTicket(ticketId);
        return ResponseEntity.ok(result);
    }
}