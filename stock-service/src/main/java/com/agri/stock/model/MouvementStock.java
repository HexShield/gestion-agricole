package com.agri.stock.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Historique des entrees / sorties de stock (quantite dans l'unite du stock). */
@Entity
@Getter @Setter @NoArgsConstructor
public class MouvementStock {

    public enum Type { ENTREE, SORTIE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Stock stock;

    @Enumerated(EnumType.STRING)
    private Type type;

    private double quantite;

    private LocalDateTime date = LocalDateTime.now();

    private String motif;

    /** Identifiant (username) de l'auteur : l'utilisateur est dans user-service. */
    private String auteur;

    /**
     * Origine du mouvement s'il vient d'un evenement (ex. RECOLTE-12). Unique : un evenement
     * livre deux fois par Kafka n'est applique qu'une fois.
     */
    @Column(unique = true)
    private String reference;
}
