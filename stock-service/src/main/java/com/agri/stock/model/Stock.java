package com.agri.stock.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Niveau de stock d'un produit agricole, tenu dans une seule unite. */
@Entity
@Getter @Setter @NoArgsConstructor
public class Stock {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String produit;

    private double quantite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Unite unite = Unite.KG;
}
