package com.agri.culture.web;

import com.agri.culture.model.Travail;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record TravailRequete(
        @NotNull(message = "Le type est obligatoire") Travail.Type type,
        @NotNull(message = "La date est obligatoire") LocalDate date,
        String description,
        String responsable,
        @PositiveOrZero(message = "Le coût ne peut pas être négatif") Double cout,
        Travail.Statut statut,
        @NotNull(message = "La culture est obligatoire") Long cultureId) {}
