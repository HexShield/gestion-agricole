package com.agri.culture.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Planification d'une culture sur une parcelle pour une saison. */
@Entity
@Getter @Setter @NoArgsConstructor
public class Culture {

    public enum Statut { PLANIFIEE, EN_COURS, RECOLTEE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomCulture;

    private String variete;

    private String saison;

    private LocalDate dateSemisPrevue;

    private LocalDate dateRecoltePrevue;

    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.PLANIFIEE;

    /** La parcelle est dans la base d'exploitation-service : simple identifiant. */
    @Column(nullable = false)
    private Long parcelleId;

    /** Copie locale du code de la parcelle, mise a jour par l'evenement ParcelleModifiee. */
    private String parcelleCode;

    /** Libelle court utilise dans les listes deroulantes. */
    public String getLibelle() {
        return nomCulture + (variete != null && !variete.isBlank() ? " " + variete : "") + " — " + parcelleCode;
    }
}
