package com.agri.culture.service;

import com.agri.culture.model.Travail;
import com.agri.culture.repository.TravailRepository;
import com.agri.culture.web.TravailRequete;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Suivi des travaux agricoles. */
@Service
@RequiredArgsConstructor
public class TravailService {

    private final TravailRepository repo;
    private final CultureService cultures;

    public Travail trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Travail introuvable"));
    }

    @Transactional
    public Travail enregistrer(Long id, TravailRequete r) {
        Travail t = id == null ? new Travail() : trouver(id);
        t.setCulture(cultures.trouver(r.cultureId()));
        t.setType(r.type());
        t.setDate(r.date());
        t.setDescription(r.description());
        t.setResponsable(r.responsable() == null || r.responsable().isBlank() ? null : r.responsable());
        t.setCout(r.cout());
        t.setStatut(r.statut() == null ? Travail.Statut.A_FAIRE : r.statut());
        return repo.save(t);
    }

    /** Un gestionnaire peut terminer tout travail ; un ouvrier seulement ceux qui lui sont confies. */
    @Transactional
    public Travail terminer(Long id, String username, boolean gestionnaire) {
        Travail t = trouver(id);
        if (!gestionnaire && !username.equals(t.getResponsable())) {
            throw new AccessDeniedException("Vous ne pouvez terminer que les travaux qui vous sont confiés");
        }
        t.setStatut(Travail.Statut.TERMINE);
        return t;
    }

    @Transactional
    public void supprimer(Long id) {
        repo.delete(trouver(id));
    }
}
