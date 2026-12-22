package com.agri.web.model;

import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Compte recu de user-service, avec ce qu'il faut pour l'afficher (initiales, couleur). */
@Getter @Setter @NoArgsConstructor
public class Utilisateur implements Serializable {

    private static final String[] COULEURS_AVATAR =
            {"#2f6b3a", "#2463b5", "#b06d00", "#6b3fb0", "#b42828", "#0f7c7c", "#8a5a2b"};

    private Long id;
    private String prenom;
    private String nom;
    private String username;
    private String telephone;
    private Role role;
    private boolean actif;

    /** Auteur dont le compte est introuvable (ou user-service arrete) : on affiche son identifiant. */
    public static Utilisateur inconnu(String username) {
        Utilisateur u = new Utilisateur();
        u.username = username;
        u.prenom = username;
        u.nom = "";
        return u;
    }

    public String getNomComplet() {
        return (prenom + " " + nom).trim();
    }

    public String getInitiales() {
        return (prenom.substring(0, 1) + (nom.isEmpty() ? "" : nom.substring(0, 1))).toUpperCase();
    }

    /** Couleur d'avatar stable, deduite de l'identifiant. */
    public String getCouleurAvatar() {
        long n = id == null ? username.hashCode() : id;
        return COULEURS_AVATAR[(int) Math.floorMod(n, (long) COULEURS_AVATAR.length)];
    }
}
