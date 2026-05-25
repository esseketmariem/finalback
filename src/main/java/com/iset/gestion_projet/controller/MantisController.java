package com.iset.gestion_projet.controller;

import com.iset.gestion_projet.DTOS.MantisResponse;
import com.iset.gestion_projet.DTOS.MantisTicketDTO;
import com.iset.gestion_projet.DTOS.SousTicketResponse;
import com.iset.gestion_projet.DTOS.TicketResponse;
import com.iset.gestion_projet.service.MantisService;
import com.iset.gestion_projet.service.SousTicketService;
import com.iset.gestion_projet.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mantis")
@RequiredArgsConstructor
public class MantisController {

    private final MantisService     mantisService;
    private final TicketService     ticketService;
    private final SousTicketService sousTicketService;

    // ── ✅ Envoyer un sous-ticket spécifique par son ID ───────────────────────
    @PostMapping("/sous-tickets/{sousTicketId}/send")
    public ResponseEntity<MantisResponse> sendSousTicketById(
            @PathVariable Long sousTicketId) {

        SousTicketResponse st = sousTicketService.getById(sousTicketId);

        if (st == null) {
            MantisResponse notFound = new MantisResponse();
            notFound.setSuccess(false);
            notFound.setMessage("Sous-ticket introuvable : " + sousTicketId);
            return ResponseEntity.badRequest().body(notFound);
        }

        if (Boolean.TRUE.equals(st.getEnvoyeSurMantis())) {
            MantisResponse already = new MantisResponse();
            already.setSuccess(false);
            already.setMessage("Ce sous-ticket est déjà sur Mantis : " + st.getMantisUrl());
            return ResponseEntity.badRequest().body(already);
        }

        MantisTicketDTO dto = buildDto(st);
        String note = buildNote(st);

        MantisResponse response = mantisService.createIssueWithNote(dto, note);

        if (response.isSuccess()) {
            sousTicketService.saveMantisInfo(
                    st.getId(),
                    response.getMantisIssueId(),
                    response.getMantisUrl()
            );
        }

        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.internalServerError().body(response);
    }

    // ── Envoyer le dernier sous-ticket créé (global) ──────────────────────────
    @PostMapping("/sous-tickets/last/send")
    public ResponseEntity<MantisResponse> sendLastSousTicket() {

        SousTicketResponse st = sousTicketService.getLastCreated();

        if (Boolean.TRUE.equals(st.getEnvoyeSurMantis())) {
            MantisResponse already = new MantisResponse();
            already.setSuccess(false);
            already.setMessage("Ce sous-ticket est déjà sur Mantis : " + st.getMantisUrl());
            return ResponseEntity.badRequest().body(already);
        }

        MantisTicketDTO dto = buildDto(st);
        String note = buildNote(st);

        MantisResponse response = mantisService.createIssueWithNote(dto, note);

        if (response.isSuccess()) {
            sousTicketService.saveMantisInfo(
                    st.getId(),
                    response.getMantisIssueId(),
                    response.getMantisUrl()
            );
        }

        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.internalServerError().body(response);
    }

    // ── Envoyer le dernier sous-ticket d'un ticket parent précis ─────────────
    @PostMapping("/tickets/{ticketId}/sous-tickets/last/send")
    public ResponseEntity<MantisResponse> sendLastSousTicketOfTicket(
            @PathVariable Long ticketId) {

        SousTicketResponse st = sousTicketService.getLastCreatedByTicket(ticketId);

        if (Boolean.TRUE.equals(st.getEnvoyeSurMantis())) {
            MantisResponse already = new MantisResponse();
            already.setSuccess(false);
            already.setMessage("Ce sous-ticket est déjà sur Mantis : " + st.getMantisUrl());
            return ResponseEntity.badRequest().body(already);
        }

        MantisTicketDTO dto = buildDto(st);
        String note = buildNote(st);

        MantisResponse response = mantisService.createIssueWithNote(dto, note);

        if (response.isSuccess()) {
            sousTicketService.saveMantisInfo(
                    st.getId(),
                    response.getMantisIssueId(),
                    response.getMantisUrl()
            );
        }

        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.internalServerError().body(response);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private MantisTicketDTO buildDto(SousTicketResponse st) {
        return MantisTicketDTO.builder()
                .summary("[" + st.getSysteme() + "] " + st.getTitre())
                .description(st.getResumeTechnique() != null
                        ? st.getResumeTechnique()
                        : st.getTitre())
                .categorie("General")
                .priorite(mapPriorite(st.getPrioriteEstimee()))
                .severite("minor")
                .projectId(1L)
                .build();
    }

    private String buildNote(SousTicketResponse st) {
        return String.format(
                "Sous-ticket #%d | Système : %s | Ticket parent #%d : %s",
                st.getId(),
                st.getSysteme(),
                st.getTicketParentId(),
                st.getTicketTitre()
        );
    }

    private String mapPriorite(String priorite) {
        if (priorite == null) return "normal";
        return switch (priorite.toUpperCase()) {
            case "HAUTE", "HIGH"                  -> "high";
            case "CRITIQUE", "CRITICAL", "URGENT" -> "urgent";
            default                               -> "normal";
        };
    }
}