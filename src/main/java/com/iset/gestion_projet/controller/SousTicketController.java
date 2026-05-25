package com.iset.gestion_projet.controller;

import com.iset.gestion_projet.DTOS.SousTicketRequest;
import com.iset.gestion_projet.DTOS.SousTicketResponse;
import com.iset.gestion_projet.service.SousTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sous-tickets")
@RequiredArgsConstructor
public class SousTicketController {

    private final SousTicketService sousTicketService;

    @PostMapping
    public ResponseEntity<SousTicketResponse> create(@RequestBody SousTicketRequest request) {
        return ResponseEntity.ok(sousTicketService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<SousTicketResponse>> getAll() {
        return ResponseEntity.ok(sousTicketService.getAll());
    }

    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<SousTicketResponse>> getByTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(sousTicketService.getByTicketId(ticketId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SousTicketResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sousTicketService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        sousTicketService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}