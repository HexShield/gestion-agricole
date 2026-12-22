package com.agri.user.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Un utilisateur de l'application. */
@Entity
@Getter @Setter @NoArgsConstructor
public class Utilisateur {

    public enum Role { ADMIN, GESTIONNAIRE, OUVRIER }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String nom;

    /** Reference utilisee par les autres services (auteur, responsable) : ne change jamais. */
    @Column(nullable = false, unique = true, updatable = false)
    private String username;

    /** Mot de passe chiffre (BCrypt). */
    @Column(nullable = false)
    private String password;

    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.OUVRIER;

    private boolean actif = true;

    public Utilisateur(String prenom, String nom, String username, Role role, String telephone) {
        this.prenom = prenom;
        this.nom = nom;
        this.username = username;
        this.role = role;
        this.telephone = telephone;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
