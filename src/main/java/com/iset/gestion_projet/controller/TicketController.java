package com.iset.gestion_projet.controller;

import com.iset.gestion_projet.DTOS.TicketRequest;
import com.iset.gestion_projet.DTOS.TicketResponse;
import com.iset.gestion_projet.entity.Statut;
import com.iset.gestion_projet.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    // ── CREATE ────────────────────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @RequestBody TicketRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        TicketResponse response = ticketService.createTicket(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── GET ALL ───────────────────────────────────────────────────────────────
    @GetMapping
    public List<TicketResponse> getAll() {
        return ticketService.getAllTickets();
    }

    // ── GET MES TICKETS ───────────────────────────────────────────────────────
    @GetMapping("/mes-tickets")
    public List<TicketResponse> getMesTickets(Authentication authentication) {
        return ticketService.getMesTickets(authentication.getName());
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public TicketResponse getById(@PathVariable Long id) {
        return ticketService.getById(id);
    }

    // ── GET BY USER ───────────────────────────────────────────────────────────
    @GetMapping("/user/{userId}")
    public List<TicketResponse> getByUser(@PathVariable Long userId) {
        return ticketService.getByUserId(userId);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody TicketRequest request) {
        try {
            return ResponseEntity.ok(ticketService.updateTicket(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    // ── FILTER A_FAIRE ────────────────────────────────────────────────────────
    @GetMapping("/todo")
    public List<TicketResponse> getTodoTickets() {
        return ticketService.getByStatut(Statut.A_FAIRE);
    }

    // ── APPROVE ───────────────────────────────────────────────────────────────
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ticketService.approveTicket(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── REJECT ────────────────────────────────────────────────────────────────
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ticketService.rejectTicket(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── START ANALYSIS ────────────────────────────────────────────────────────
    @PutMapping("/{id}/start-analysis")
    public ResponseEntity<?> startAnalysis(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ticketService.startAnalysis(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── COMPLETE ANALYSIS ─────────────────────────────────────────────────────
    @PutMapping("/{id}/complete-analysis")
    public ResponseEntity<?> completeAnalysis(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ticketService.completeAnalysis(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}