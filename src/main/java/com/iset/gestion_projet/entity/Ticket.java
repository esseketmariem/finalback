package com.iset.gestion_projet.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private Statut statut;

    @Enumerated(EnumType.STRING)
    private Priorite priorite;

    private LocalDate dateCreation;
    private LocalDate dateSouhaite;
    private LocalDate dateMiseAJour;

    @Column(columnDefinition = "TEXT")
    private String aiSummary;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean analyseIAEffectuee = false;

    // ── BA assigned via analyse IA ────────────────────────────────────────
    @Column(name = "assigned_ba_id")
    private Long assignedBaId;                          // ← ADD THIS

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "tickets"})
    private User createdBy;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"ticket", "hibernateLazyInitializer", "handler"})
    private List<Commentaire> commentaires;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"ticket", "hibernateLazyInitializer", "handler"})
    private List<SousTicket> sousTickets;

    @PrePersist
    public void prePersist() {
        this.dateCreation  = LocalDate.now();
        this.dateMiseAJour = LocalDate.now();
        if (this.statut == null)             this.statut = Statut.A_FAIRE;
        if (this.analyseIAEffectuee == null) this.analyseIAEffectuee = false;
    }

    @PreUpdate
    public void preUpdate() {
        this.dateMiseAJour = LocalDate.now();
    }
}