package com.iset.gestion_projet.DTOS;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CommentaireResponse {
    private Long id;

    // ✅ FIX: "commentaire" → "contenu"  (both dashboards expect c.contenu)
    private String contenu;

    private Long ticketId;
    private Long userId;

    // ✅ FIX: "nomAuteur" split → "auteurPrenom" + "auteurNom"
    //         (both dashboards expect c.auteurPrenom and c.auteurNom)
    private String auteurPrenom;
    private String auteurNom;

    // ✅ FIX: added "dateCreation"
    //         (both dashboards expect c.dateCreation | date:'dd/MM/yyyy HH:mm')
    private LocalDateTime dateCreation;
}