package com.agri.web.api;

import java.util.Map;
import lombok.Getter;
import org.springframework.validation.BindingResult;

/** Erreur renvoyee par un service (ou service injoignable : statut 503). */
@Getter
public class ApiException extends RuntimeException {

    private final int statut;
    private final Map<String, String> champs;

    public ApiException(int statut, String message, Map<String, String> champs) {
        super(message);
        this.statut = statut;
        this.champs = champs == null ? Map.of() : champs;
    }

    /** Affiche les erreurs sous les champs du formulaire ; relance l'exception s'il n'y en a pas. */
    public void reporterSur(BindingResult formulaire) {
        if (champs.isEmpty()) {
            throw this;
        }
        champs.forEach((champ, message) -> formulaire.rejectValue(champ, "api", message));
    }
}
