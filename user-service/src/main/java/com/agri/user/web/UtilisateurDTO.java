package com.agri.user.web;

import com.agri.user.model.Utilisateur;

/** Compte tel qu'il est expose par l'API : jamais le mot de passe. */
public record UtilisateurDTO(Long id, String prenom, String nom, String username, String telephone,
                             Utilisateur.Role role, boolean actif) {

    public static UtilisateurDTO de(Utilisateur u) {
        return new UtilisateurDTO(u.getId(), u.getPrenom(), u.getNom(), u.getUsername(), u.getTelephone(),
                u.getRole(), u.isActif());
    }

    /** Version visible par toute l'equipe : sans le telephone. */
    public static UtilisateurDTO sansTelephone(Utilisateur u) {
        return new UtilisateurDTO(u.getId(), u.getPrenom(), u.getNom(), u.getUsername(), null,
                u.getRole(), u.isActif());
    }
}
