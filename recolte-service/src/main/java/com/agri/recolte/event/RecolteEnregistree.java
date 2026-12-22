package com.agri.recolte.event;

import java.time.LocalDate;

/** Sujet "recoltes" : une recolte vient d'etre saisie (recolte-service). */
public record RecolteEnregistree(Long recolteId, Long cultureId, String produit,
                                 double quantite, String unite, String parcelleCode,
                                 String auteur, LocalDate date) {}
