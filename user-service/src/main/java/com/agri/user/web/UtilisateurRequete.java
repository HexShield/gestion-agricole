package com.agri.user.web;

import com.agri.user.model.Utilisateur;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Creation / modification d'un compte. motDePasse : obligatoire a la creation, vide = inchange ensuite. */
public record UtilisateurRequete(
        @NotBlank(message = "Le prénom est obligatoire") String prenom,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "L'identifiant est obligatoire")
        @Pattern(regexp = "[a-zA-Z0-9._-]{3,30}", message = "3 à 30 caractères : lettres, chiffres, . _ -") String username,
        String telephone,
        @NotNull(message = "Le rôle est obligatoire") Utilisateur.Role role,
        boolean actif,
        String motDePasse) {}
