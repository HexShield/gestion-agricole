package com.agri.web.security;

import com.agri.web.model.Utilisateur;
import java.io.Serializable;
import org.springframework.security.core.AuthenticatedPrincipal;

/** Utilisateur connecte et son jeton JWT, gardes en session cote serveur (jamais envoyes au navigateur). */
public record Connecte(Utilisateur utilisateur, String token) implements AuthenticatedPrincipal, Serializable {

    @Override
    public String getName() {
        return utilisateur.getUsername();
    }

    @Override
    public String toString() {
        return "Connecte[" + getName() + "]"; // le jeton ne doit pas apparaitre dans les journaux
    }
}
