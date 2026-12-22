package com.agri.web.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire de creation / modification d'un compte. Les regles sont verifiees par user-service. */
@Getter @Setter @NoArgsConstructor
public class UtilisateurForm {

    private Long id;
    private String prenom;
    private String nom;
    private String username;
    private String telephone;
    private Role role = Role.OUVRIER;
    private boolean actif = true;
    /** Obligatoire a la creation ; vide = inchange en modification. */
    private String motDePasse;

    public static UtilisateurForm de(Utilisateur u) {
        UtilisateurForm f = new UtilisateurForm();
        f.id = u.getId();
        f.prenom = u.getPrenom();
        f.nom = u.getNom();
        f.username = u.getUsername();
        f.telephone = u.getTelephone();
        f.role = u.getRole();
        f.actif = u.isActif();
        return f;
    }
}
