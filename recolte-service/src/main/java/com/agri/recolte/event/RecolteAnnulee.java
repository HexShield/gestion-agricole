package com.agri.recolte.event;

/** Sujet "recoltes" : demande d'annulation d'une recolte (recolte-service), 1re etape de la Saga. */
public record RecolteAnnulee(Long recolteId, Long cultureId, String produit, double quantite, String unite, String auteur) {}
