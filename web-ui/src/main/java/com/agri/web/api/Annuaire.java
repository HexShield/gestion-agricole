package com.agri.web.api;

import com.agri.web.model.Utilisateur;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Noms de l'equipe. Les autres services ne connaissent que l'identifiant (username) d'un auteur
 * ou d'un responsable ; l'interface retrouve ici la personne a afficher.
 */
@Component
@RequiredArgsConstructor
public class Annuaire {

    private final ApiClient api;

    /** Utilise dans les pages : ${personnes.get(t.responsable)}. Vide si user-service est arrete. */
    public Personnes personnes() {
        try {
            return new Personnes(api.liste("/api/utilisateurs/annuaire", Utilisateur[].class));
        } catch (ApiException e) {
            if (e.getStatut() == 401) {
                throw e;
            }
            return new Personnes(List.of());
        }
    }

    public static class Personnes {

        private final Map<String, Utilisateur> parUsername;

        Personnes(List<Utilisateur> utilisateurs) {
            parUsername = utilisateurs.stream().collect(Collectors.toMap(Utilisateur::getUsername, Function.identity()));
        }

        /** Comptes actifs, tries par prenom (choix d'un responsable). */
        public List<Utilisateur> actifs() {
            return parUsername.values().stream().filter(Utilisateur::isActif)
                    .sorted(Comparator.comparing(Utilisateur::getPrenom)).toList();
        }

        public Utilisateur get(String username) {
            if (username == null || username.isEmpty()) {
                return null;
            }
            Utilisateur u = parUsername.get(username);
            return u != null ? u : Utilisateur.inconnu(username);
        }
    }
}
