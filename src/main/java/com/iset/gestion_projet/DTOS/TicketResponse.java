package com.iset.gestion_projet.DTOS;

import com.iset.gestion_projet.entity.Priorite;
import com.iset.gestion_projet.entity.Statut;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TicketResponse {

    private Long      id;
    private String    titre;
    private String    description;
    private Statut    statut;
    private Priorite  priorite;
    private LocalDate dateCreation;
    private LocalDate dateSouhaite;
    private LocalDate dateMiseAJour;
    private Boolean   analyseIAEffectuee;
    private String    aiSummary;
    private Long      userId;       // ← ajouté : retourné au frontend
    private String    userNomComplet; // ← ajouté : pratique pour l'affichage
}