package com.iset.gestion_projet.service;

import com.iset.gestion_projet.DTOS.SousTicketRequest;
import com.iset.gestion_projet.DTOS.SousTicketResponse;
import com.iset.gestion_projet.entity.SousTicket;
import com.iset.gestion_projet.entity.Ticket;
import com.iset.gestion_projet.repository.SousTicketRepository;
import com.iset.gestion_projet.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SousTicketService {

    private final SousTicketRepository sousTicketRepository;
    private final TicketRepository     ticketRepository;

    // ── CRÉER UN SOUS-TICKET ──────────────────────────────────────────────────
    @Transactional
    public SousTicketResponse create(SousTicketRequest request) {
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException(
                        "Ticket parent #" + request.getTicketId() + " introuvable"));

        SousTicket st = SousTicket.builder()
                .titre(request.getTitre())
                .resumeTechnique(request.getDescription())
                .systeme("DEFAULT")
                .prioriteEstimee("normal")
                .ticket(ticket)
                .build();

        return toResponse(sousTicketRepository.save(st));
    }

    // ── RÉCUPÉRER PAR ID ──────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public SousTicketResponse getById(Long id) {
        SousTicket st = sousTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SousTicket #" + id + " introuvable"));
        return toResponse(st);
    }

    // ── RÉCUPÉRER PAR TICKET PARENT ───────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<SousTicketResponse> getByTicketId(Long ticketId) {
        return sousTicketRepository.findByTicketId(ticketId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── RÉCUPÉRER PAR SYSTÈME ─────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<SousTicketResponse> getBySysteme(String systeme) {
        return sousTicketRepository.findBySysteme(systeme)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── RÉCUPÉRER TOUS ────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<SousTicketResponse> getAll() {
        return sousTicketRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── SUPPRIMER PAR ID ──────────────────────────────────────────────────────
    @Transactional
    public void deleteById(Long id) {
        if (!sousTicketRepository.existsById(id)) {
            throw new RuntimeException("SousTicket #" + id + " introuvable");
        }
        sousTicketRepository.deleteById(id);
    }

    // ── SUPPRIMER PAR TICKET PARENT ───────────────────────────────────────────
    @Transactional
    public void deleteByTicketId(Long ticketId) {
        sousTicketRepository.deleteByTicketId(ticketId);
    }

    // ── MANTIS : dernier sous-ticket créé (global) ────────────────────────────
    @Transactional(readOnly = true)
    public SousTicketResponse getLastCreated() {
        SousTicket st = sousTicketRepository
                .findTopByOrderByIdDescWithTicket()
                .orElseThrow(() -> new RuntimeException("Aucun sous-ticket trouvé"));
        return toResponse(st);
    }

    // ── MANTIS : dernier sous-ticket d'un ticket parent ───────────────────────
    @Transactional(readOnly = true)
    public SousTicketResponse getLastCreatedByTicket(Long ticketId) {
        SousTicket st = sousTicketRepository
                .findTopByTicketIdOrderByIdDescWithTicket(ticketId)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun sous-ticket pour le ticket #" + ticketId));
        return toResponse(st);
    }

    // ── MANTIS : sauvegarder l'ID Mantis après envoi ──────────────────────────
    @Transactional
    public void saveMantisInfo(Long sousTicketId, String mantisIssueId, String mantisUrl) {
        SousTicket st = sousTicketRepository.findById(sousTicketId)
                .orElseThrow(() -> new RuntimeException(
                        "SousTicket #" + sousTicketId + " introuvable"));
        st.setMantisIssueId(mantisIssueId);
        st.setMantisUrl(mantisUrl);
        st.setEnvoyeSurMantis(true);
        sousTicketRepository.save(st);
    }

    // ── MAPPER entité → DTO ───────────────────────────────────────────────────
    private SousTicketResponse toResponse(SousTicket st) {
        return SousTicketResponse.builder()
                .id(st.getId())
                .systeme(st.getSysteme())
                .titre(st.getTitre())
                .resumeTechnique(st.getResumeTechnique())
                .prioriteEstimee(st.getPrioriteEstimee())
                .ticketParentId(st.getTicket() != null ? st.getTicket().getId() : null)
                .ticketTitre(st.getTicket() != null ? st.getTicket().getTitre() : null)
                .mantisIssueId(st.getMantisIssueId())
                .mantisUrl(st.getMantisUrl())
                .envoyeSurMantis(st.getEnvoyeSurMantis())
                .build();
    }
}