package com.iset.gestion_projet.service;

import com.iset.gestion_projet.DTOS.MantisResponse;
import com.iset.gestion_projet.DTOS.MantisTicketDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MantisService {

    @Value("${mantis.api.url}")
    private String mantisApiUrl;   // e.g. http://localhost:8090/api/rest

    @Value("${mantis.api.token}")
    private String mantisToken;

    private final RestTemplate restTemplate;

    // ── Base URL for issue view links (strips /api/rest) ──────────────────────
    private String mantisBaseUrl() {
        return mantisApiUrl.replace("/api/rest", "");
    }

    // ── Build auth headers ────────────────────────────────────────────────────
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        // Mantis REST API expects the token directly (no "Bearer" prefix)
        headers.set("Authorization", mantisToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
        return headers;
    }

    public MantisResponse createIssue(MantisTicketDTO ticket) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("summary",     ticket.getSummary());
            body.put("description", ticket.getDescription());
            body.put("project",     Map.of("id", ticket.getProjectId()));
            body.put("category",    Map.of("name", ticket.getCategorie()));
            body.put("priority",    Map.of("name", ticket.getPriorite()));
            body.put("severity",    Map.of("name", ticket.getSeverite()));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, buildHeaders());

            System.out.println("=== MANTIS REQUEST ===");
            System.out.println("URL: " + mantisApiUrl + "/issues");
            System.out.println("Body: " + body);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    mantisApiUrl + "/issues", request, Map.class
            );

            System.out.println("=== MANTIS RESPONSE ===");
            System.out.println("Status: " + response.getStatusCode());
            System.out.println("Body: " + response.getBody());

            if (response.getBody() == null) {
                return error("Mantis a retourné une réponse vide");
            }

            Object issueObj = response.getBody().get("issue");
            if (issueObj == null) {
                return error("Réponse Mantis invalide — champ 'issue' absent. Body: "
                        + response.getBody());
            }

            Map issue = (Map) issueObj;
            Object idObj = issue.get("id");
            if (idObj == null) {
                return error("Réponse Mantis invalide — champ 'id' absent dans issue: " + issue);
            }

            String issueId = idObj.toString();
            String viewUrl = mantisBaseUrl() + "/view.php?id=" + issueId;

            System.out.println("=== MANTIS SUCCESS === issueId=" + issueId + " url=" + viewUrl);

            MantisResponse result = new MantisResponse();
            result.setMantisIssueId(issueId);
            result.setMantisUrl(viewUrl);
            result.setSuccess(true);
            result.setMessage("Ticket créé avec succès sur Mantis");
            return result;

        } catch (HttpClientErrorException e) {
            System.out.println("=== MANTIS HTTP ERROR ===");
            System.out.println("Status: " + e.getStatusCode());
            System.out.println("Body: " + e.getResponseBodyAsString());
            return error("Erreur HTTP Mantis " + e.getStatusCode()
                    + " : " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.out.println("=== MANTIS EXCEPTION ===");
            e.printStackTrace();
            return error("Erreur Mantis : " + e.getMessage());
        }
    }

    public MantisResponse createIssueWithNote(MantisTicketDTO ticket, String noteText) {
        MantisResponse response = createIssue(ticket);
        if (!response.isSuccess()) return response;

        if (noteText != null && !noteText.isBlank()) {
            try {
                Map<String, Object> body = Map.of("text", noteText);
                HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, buildHeaders());

                restTemplate.postForEntity(
                        mantisApiUrl + "/issues/" + response.getMantisIssueId() + "/notes",
                        req, Map.class
                );
                System.out.println("=== MANTIS NOTE ADDED ===");
            } catch (Exception e) {
                System.out.println("=== MANTIS NOTE FAILED: " + e.getMessage() + " ===");
                response.setMessage(response.getMessage()
                        + " (note non ajoutée : " + e.getMessage() + ")");
            }
        }
        return response;
    }

    private MantisResponse error(String message) {
        MantisResponse r = new MantisResponse();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}