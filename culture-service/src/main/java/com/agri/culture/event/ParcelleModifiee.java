package com.agri.culture.event;

/** Sujet "parcelles" : le code d'une parcelle a change (exploitation-service). */
public record ParcelleModifiee(Long parcelleId, String code) {}
