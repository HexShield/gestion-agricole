package com.agri.recolte.client;

import java.time.LocalDate;

/** Informations d'une culture utiles a recolte-service. */
public record CultureDTO(Long id, String nomCulture, String parcelleCode, LocalDate dateSemisPrevue, String statut) {}
