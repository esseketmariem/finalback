package com.iset.gestion_projet.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "sous_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SousTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String systeme;

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String resumeTechnique;

    private String prioriteEstimee;

    private LocalDate dateCreation;
    @Column(name = "mantis_issue_id")
    private String mantisIssueId;

    @Column(name = "mantis_url")
    private String mantisUrl;

    @Column(name = "envoye_sur_mantis")
    @Builder.Default
    private Boolean envoyeSurMantis = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Ticket ticket;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDate.now();
    }
}