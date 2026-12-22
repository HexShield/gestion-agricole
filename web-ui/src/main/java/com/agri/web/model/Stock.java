package com.agri.web.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class Stock {
    private Long id;
    private String produit;
    private double quantite;
    private Unite unite;
}
