package com.agri.recolte.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Enregistrement d'une recolte ; alimente le stock par evenement. */
@Entity
@Getter @Setter @NoArgsConstructor
public class Recolte {

    /** ANNULATION_EN_COURS : en attente de la reponse de stock-service. */
    public enum Statut { ENREGISTREE, ANNULATION_EN_COURS }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    private double quantite;

    @Enumerated(EnumType.STRING)
    private Unite unite;

    private String qualite;

    /** La culture est dans une autre base : simple identifiant + copie des informations utiles. */
    @Column(nullable = false)
    private Long cultureId;

    private String nomCulture;

    private String parcelleCode;

    /** Identifiant (username) de l'utilisateur ayant saisi la recolte. */
    private String auteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.ENREGISTREE;

    /** Motif du dernier refus d'annulation (ex. stock insuffisant). */
    private String refusAnnulation;
}
