package com.iset.gestion_projet.Request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.iset.gestion_projet.entity.Role;
import lombok.*;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserRequest {

    private String    nom;
    private String    prenom;
    private String    email;
    private String    password;
    private Role      role;
    private String    telephone;
    private String    poste;
    private String    equipe;           // ← ajouté
    private LocalDate dateNaissance;    // ← ajouté
    private String    avatarUrl;
}