package com.agri.web.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter @Setter @NoArgsConstructor
public class Culture {

    @Getter @RequiredArgsConstructor
    public enum Statut {
        PLANIFIEE("Planifiée", "info"), EN_COURS("En cours", "primary"), RECOLTEE("Récoltée", "success");

        private final String label;
        private final String couleur;
    }

    private Long id;
    private String nomCulture;
    private String variete;
    private String saison;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateSemisPrevue;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateRecoltePrevue;

    private Statut statut = Statut.PLANIFIEE;
    private Long parcelleId;
    private String parcelleCode;
    private String libelle;
}
