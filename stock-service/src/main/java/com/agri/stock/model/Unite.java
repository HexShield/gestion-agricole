package com.agri.stock.model;

/** Unites de quantite avec conversion (base : kg). */
public enum Unite {
    KG("kg", 1), QUINTAL("quintal", 100), TONNE("tonne", 1000);

    private final String label;
    private final double enKg;

    Unite(String label, double enKg) {
        this.label = label;
        this.enKg = enKg;
    }

    public String getLabel() { return label; }

    /** Convertit une quantite exprimee dans cette unite vers l'unite cible. */
    public double convertir(double quantite, Unite cible) {
        return quantite * enKg / cible.enKg;
    }
}
