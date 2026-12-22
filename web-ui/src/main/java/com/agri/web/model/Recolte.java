package com.agri.web.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter @Setter @NoArgsConstructor
public class Recolte {

    public enum Statut { ENREGISTREE, ANNULATION_EN_COURS }

    private Long id;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    private Double quantite;
    private Unite unite = Unite.KG;
    private String qualite;
    private Long cultureId;
    private String nomCulture;
    private String parcelleCode;
    private String auteur;
    private Statut statut;
    private String refusAnnulation;
}
