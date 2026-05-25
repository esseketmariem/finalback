package com.iset.gestion_projet.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Service d'appel au modèle Llama 3.2 via Ollama (HTTP local).
 *
 * Ollama doit tourner en local sur le port configuré (défaut 11434).
 * Commande de démarrage : ollama run llama3.2
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OllamaService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /** URL de base d'Ollama — configurable dans application.properties */
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    /** Modèle à utiliser */
    @Value("${ollama.model:llama3.2}")
    private String model;

    /**
     * Envoie un prompt à Llama 3.2 et retourne la réponse textuelle.
     *
     * @param prompt Le prompt complet à envoyer
     * @return La réponse générée par le modèle
     */
    public String generate(String prompt) {
        String url = ollamaBaseUrl + "/api/generate";

        // Corps de la requête Ollama
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("prompt", prompt);
        body.put("stream", false);   // On attend la réponse complète

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            log.info("[Ollama] Envoi du prompt au modèle '{}' — {} caractères", model, prompt.length());

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                String result = root.path("response").asText();
                log.info("[Ollama] Réponse reçue — {} caractères", result.length());
                return result;
            } else {
                log.error("[Ollama] Réponse inattendue : {}", response.getStatusCode());
                throw new RuntimeException("Ollama a retourné un statut inattendu : " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("[Ollama] Erreur lors de l'appel : {}", e.getMessage());
            throw new RuntimeException("Impossible de joindre Ollama. Vérifiez qu'il est démarré sur " + ollamaBaseUrl, e);
        }
    }

    /**
     * Construit le prompt d'analyse pour un système spécifique.
     *
     * @param titreTicket     Titre du ticket métier
     * @param descriptionTicket Description complète du ticket
     * @param systeme         Code du système impacté (ex: "ERP")
     * @param nomSysteme      Nom lisible du système (ex: "ERP SAP - Finance")
     * @return Prompt formaté pour Llama
     */
    public String buildPromptSysteme(
            String titreTicket,
            String descriptionTicket,
            String systeme,
            String nomSysteme
    ) {
        return String.format("""
                Tu es un expert en architecture SI et analyse fonctionnelle.
                
                Un Business Analyst t'a soumis un ticket métier et a identifié que le système "%s (%s)" est impacté.
                
                === TICKET MÉTIER ===
                Titre : %s
                Description : %s
                === FIN TICKET ===
                
                Ta mission :
                1. Analyse l'impact de ce besoin métier sur le système %s
                2. Rédige un résumé technique concis (5 à 8 lignes max) qui explique :
                   - Quelles fonctionnalités/modules du système sont affectées
                   - Les actions techniques à mener (développement, configuration, migration)
                   - Les dépendances ou risques identifiés
                3. Propose un titre court et technique pour le sous-ticket (max 10 mots)
                4. Estime la priorité : HAUTE, MOYENNE ou BASSE
                
                Réponds UNIQUEMENT en JSON valide avec cette structure exacte, sans texte avant ni après :
                {
                  "titre": "...",
                  "resumeTechnique": "...",
                  "prioriteEstimee": "HAUTE|MOYENNE|BASSE"
                }
                """,
                nomSysteme, systeme,
                titreTicket, descriptionTicket,
                nomSysteme
        );
    }

    /**
     * Construit le prompt pour la synthèse globale du ticket.
     */
    public String buildPromptSynthese(
            String titreTicket,
            String descriptionTicket,
            java.util.List<String> systemes
    ) {
        return String.format("""
                Tu es un expert Business Analyst senior.
                
                Analyse ce ticket métier et les systèmes impactés, puis fournis une synthèse exécutive.
                
                === TICKET MÉTIER ===
                Titre : %s
                Description : %s
                === FIN TICKET ===
                
                Systèmes impactés identifiés : %s
                
                Fournis une synthèse en 4 à 6 lignes qui couvre :
                - La nature du besoin fonctionnel
                - La complexité globale estimée
                - Les principaux risques techniques
                - Une recommandation de priorisation
                
                Réponds uniquement en texte clair, sans JSON, sans bullet points.
                """,
                titreTicket,
                descriptionTicket,
                String.join(", ", systemes)
        );
    }
}