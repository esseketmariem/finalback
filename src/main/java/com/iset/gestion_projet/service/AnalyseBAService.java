package com.iset.gestion_projet.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iset.gestion_projet.DTOS.AnalyseBARequest;
import com.iset.gestion_projet.DTOS.AnalyseBAResponse;
import com.iset.gestion_projet.DTOS.SousTicketResponse;
import com.iset.gestion_projet.entity.SousTicket;
import com.iset.gestion_projet.entity.Ticket;
import com.iset.gestion_projet.repository.SousTicketRepository;
import com.iset.gestion_projet.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyseBAService {

    private final TicketRepository     ticketRepository;
    private final SousTicketRepository sousTicketRepository;
    private final OllamaService        ollamaService;
    private final ObjectMapper         objectMapper;

    private static final Map<String, String> SYSTEMES = new java.util.LinkedHashMap<>() {{
        put("DME",         "DME - Direction du Matériel et de l'Équipement");
        put("DMFI",        "DMFI - Direction du Management Financier et Informatique");
        put("IT",          "IT - Système d'Information & Infrastructure");
        put("DRC",         "DRC - Direction des Ressources et de la Communication");
        put("DFR",         "DFR - Direction Financière et des Ressources");
        put("DCF",         "DCF - Direction du Contrôle et de la Formation");
        put("DMM",         "DMM - Direction du Matériel et de la Maintenance");
        put("DRT",         "DRT - Direction des Relations et du Travail");
        put("INFO_CENTRE", "INFO CENTRE - Centre d'Information");
        put("1200",        "1200 - Système 1200");
        put("NOC_DATA",    "NOC DATA - Network Operations Center Data");
        put("BOM",         "BOM - Bill of Materials / Gestion des Nomenclatures");
        put("PORTAIL",     "PORTAIL - Portail Web & Applications");
        put("DCWI",        "DCWI - Direction du Commerce et des Wires Interconnexions");
    }};

    // ─────────────────────────────────────────────────────────────────────
    // Méthodes publiques
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public AnalyseBAResponse analyserEtGenererSousTickets(AnalyseBARequest request) {

        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException(
                        "Ticket introuvable avec l'id : " + request.getTicketId()));

        log.info("[AnalyseBA] Début analyse ticket #{} — {} systèmes sélectionnés",
                ticket.getId(), request.getSystemesImpactes().size());

        // Supprimer les anciens sous-tickets si re-analyse
        List<SousTicket> anciens = sousTicketRepository.findByTicketId(ticket.getId());
        if (!anciens.isEmpty()) {
            log.info("[AnalyseBA] Suppression de {} sous-ticket(s) existants", anciens.size());
            sousTicketRepository.deleteByTicketId(ticket.getId());
        }

        // Synthèse globale via Llama
        String syntheseIA = genererSynthese(ticket, request.getSystemesImpactes());

        // ✅ FIX: marquer le ticket comme analysé ET sauvegarder la synthèse
        ticket.setAiSummary(syntheseIA);
        ticket.setAnalyseIAEffectuee(true);
        ticketRepository.save(ticket);

        // Générer un sous-ticket par système
        List<SousTicketResponse> sousTicketResponses = new ArrayList<>();

        for (String codeSysteme : request.getSystemesImpactes()) {
            String nomSysteme = SYSTEMES.getOrDefault(codeSysteme, codeSysteme);
            log.info("[AnalyseBA] Analyse du système : {} ({})", codeSysteme, nomSysteme);

            SousTicketIAResult result = analyserSysteme(
                    ticket.getTitre(), ticket.getDescription(), codeSysteme, nomSysteme);

            SousTicket sousTicket = SousTicket.builder()
                    .systeme(codeSysteme)
                    .titre(result.titre())
                    .resumeTechnique(result.resumeTechnique())
                    .prioriteEstimee(result.prioriteEstimee())
                    .ticket(ticket)
                    .build();

            SousTicket saved = sousTicketRepository.save(sousTicket);
            log.info("[AnalyseBA] Sous-ticket #{} créé pour {}", saved.getId(), codeSysteme);
            sousTicketResponses.add(mapToResponse(saved));
        }

        log.info("[AnalyseBA] Analyse terminée — {} sous-ticket(s) créés", sousTicketResponses.size());

        return AnalyseBAResponse.builder()
                .ticketId(ticket.getId())
                .titreTicket(ticket.getTitre())
                .syntheseIA(syntheseIA)
                .sousTickets(sousTicketResponses)
                .nbSystemes(request.getSystemesImpactes().size())
                .build();
    }

    /**
     * Récupère l'analyse existante SANS relancer Llama.
     * Retourne null si aucun sous-ticket trouvé → controller renvoie 404.
     */
    public AnalyseBAResponse getAnalyseByTicket(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(
                        "Ticket introuvable avec l'id : " + ticketId));

        List<SousTicket> sousTickets = sousTicketRepository.findByTicketId(ticketId);

        if (sousTickets.isEmpty()) {
            log.info("[AnalyseBA] Aucune analyse existante pour ticket #{}", ticketId);
            return null;
        }

        List<SousTicketResponse> responses = sousTickets.stream()
                .map(this::mapToResponse)
                .toList();

        log.info("[AnalyseBA] Récupération analyse ticket #{} — {} sous-ticket(s)",
                ticketId, responses.size());

        return AnalyseBAResponse.builder()
                .ticketId(ticket.getId())
                .titreTicket(ticket.getTitre())
                .syntheseIA(ticket.getAiSummary())
                .sousTickets(responses)
                .nbSystemes(responses.size())
                .build();
    }

    public List<SousTicketResponse> getSousTicketsByTicket(Long ticketId) {
        return sousTicketRepository.findByTicketId(ticketId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Méthodes privées
    // ─────────────────────────────────────────────────────────────────────

    private SousTicketIAResult analyserSysteme(
            String titreTicket, String descriptionTicket,
            String codeSysteme, String nomSysteme) {

        String prompt  = ollamaService.buildPromptSysteme(
                titreTicket, descriptionTicket, codeSysteme, nomSysteme);
        String reponse = ollamaService.generate(prompt);
        return parseReponseSysteme(reponse, codeSysteme, nomSysteme);
    }

    private String genererSynthese(Ticket ticket, List<String> systemes) {
        List<String> noms = systemes.stream()
                .map(s -> SYSTEMES.getOrDefault(s, s))
                .toList();
        String prompt = ollamaService.buildPromptSynthese(
                ticket.getTitre(), ticket.getDescription(), noms);
        try {
            return ollamaService.generate(prompt);
        } catch (Exception e) {
            log.warn("[AnalyseBA] Erreur synthèse globale : {}", e.getMessage());
            return "Synthèse non disponible.";
        }
    }

    private SousTicketIAResult parseReponseSysteme(
            String reponseIA, String codeSysteme, String nomSysteme) {
        try {
            String jsonClean = extraireJson(reponseIA);
            JsonNode node    = objectMapper.readTree(jsonClean);
            return new SousTicketIAResult(
                    node.path("titre").asText("Analyse " + nomSysteme + " — " + codeSysteme),
                    node.path("resumeTechnique").asText(reponseIA),
                    normaliserPriorite(node.path("prioriteEstimee").asText("MOYENNE")));
        } catch (Exception e) {
            log.warn("[AnalyseBA] JSON invalide pour {}, texte brut utilisé", codeSysteme);
            return new SousTicketIAResult(
                    "Analyse technique — " + nomSysteme,
                    reponseIA,
                    "MOYENNE");
        }
    }

    private String extraireJson(String texte) {
        int debut = texte.indexOf('{');
        int fin   = texte.lastIndexOf('}');
        if (debut >= 0 && fin > debut) {
            return texte.substring(debut, fin + 1);
        }
        return texte;
    }

    private String normaliserPriorite(String priorite) {
        if (priorite == null) {
            return "MOYENNE";
        }
        return switch (priorite.toUpperCase().trim()) {
            case "HAUTE", "HIGH", "ÉLEVÉE", "ELEVEE" -> "HAUTE";
            case "BASSE", "LOW", "FAIBLE"             -> "BASSE";
            default                                    -> "MOYENNE";
        };
    }

    private SousTicketResponse mapToResponse(SousTicket s) {
        return SousTicketResponse.builder()
                .id(s.getId())
                .systeme(s.getSysteme())
                .titre(s.getTitre())
                .resumeTechnique(s.getResumeTechnique())
                .prioriteEstimee(s.getPrioriteEstimee())
                .ticketParentId(s.getTicket().getId())
                .build();
    }

    private record SousTicketIAResult(
            String titre,
            String resumeTechnique,
            String prioriteEstimee
    ) {}
}