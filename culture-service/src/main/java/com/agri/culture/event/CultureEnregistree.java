package com.agri.culture.event;

/** Sujet "cultures" : culture creee ou deplacee sur une autre parcelle. */
public record CultureEnregistree(Long cultureId, Long parcelleId) {}
