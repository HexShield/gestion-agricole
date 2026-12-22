package com.agri.web.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class MouvementStock {

    @Getter @RequiredArgsConstructor
    public enum Type {
        ENTREE("Entrée", "success"), SORTIE("Sortie", "warning");

        private final String label;
        private final String couleur;
    }

    private Long id;
    private Stock stock;
    private Type type;
    private double quantite;
    private LocalDateTime date;
    private String motif;
    private String auteur;
}
