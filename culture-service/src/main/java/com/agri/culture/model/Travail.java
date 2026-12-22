package com.agri.culture.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Un travail agricole (labour, semis, irrigation...) lie a une culture. */
@Entity
@Getter @Setter @NoArgsConstructor
public class Travail {

    public enum Type { LABOUR, SEMIS, IRRIGATION, FERTILISATION, TRAITEMENT, DESHERBAGE, RECOLTE, AUTRE }

    public enum Statut { A_FAIRE, EN_COURS, TERMINE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Type type;

    private LocalDate date;

    private String description;

    /** Identifiant (username) de la personne chargee du travail, facultatif. */
    private String responsable;

    /** Cout en DH. */
    private Double cout;

    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.A_FAIRE;

    @ManyToOne(optional = false)
    private Culture culture;

    /** Travail non termine dont la date est depassee. */
    public boolean isEnRetard() {
        return statut != Statut.TERMINE && date != null && date.isBefore(LocalDate.now());
    }
}
