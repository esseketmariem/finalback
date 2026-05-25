package com.iset.gestion_projet.entity;

public enum Statut {
    A_FAIRE,
    EN_COURS,       // ← ticket créé (remplace A_FAIRE à la création)
    IN_ANALYSIS,    // ← analyse BA en cours
    ANALYZED,       // ← analyse terminée
    APPROUVE,
    REJETE
}