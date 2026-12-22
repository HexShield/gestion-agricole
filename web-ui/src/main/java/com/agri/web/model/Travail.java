package com.agri.web.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter @Setter @NoArgsConstructor
public class Travail {

    @Getter @RequiredArgsConstructor
    public enum Type {
        LABOUR("Labour", "bi-tools"), SEMIS("Semis", "bi-flower1"), IRRIGATION("Irrigation", "bi-droplet"),
        FERTILISATION("Fertilisation", "bi-basket"), TRAITEMENT("Traitement", "bi-shield-check"),
        DESHERBAGE("Désherbage", "bi-scissors"), RECOLTE("Récolte", "bi-truck"), AUTRE("Autre", "bi-three-dots");

        private final String label;
        private final String icone;
    }

    @Getter @RequiredArgsConstructor
    public enum Statut {
        A_FAIRE("À faire", "warning"), EN_COURS("En cours", "primary"), TERMINE("Terminé", "success");

        private final String label;
        private final String couleur;
    }

    private Long id;
    private Type type;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    private String description;
    /** Identifiant du responsable ; son nom est cherche dans l'annuaire. */
    private String responsable;
    private Double cout;
    private Statut statut = Statut.A_FAIRE;
    private Culture culture;
    private boolean enRetard;
    /** Choix du formulaire. */
    private Long cultureId;
}
