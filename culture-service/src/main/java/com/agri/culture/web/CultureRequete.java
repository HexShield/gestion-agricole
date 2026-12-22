package com.agri.culture.web;

import com.agri.culture.model.Culture;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CultureRequete(
        @NotBlank(message = "Le nom de la culture est obligatoire") String nomCulture,
        String variete,
        String saison,
        LocalDate dateSemisPrevue,
        LocalDate dateRecoltePrevue,
        Culture.Statut statut,
        @NotNull(message = "La parcelle est obligatoire") Long parcelleId) {}
