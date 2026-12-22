package com.agri.culture.service;

import com.agri.culture.client.ParcelleLecteur;
import com.agri.culture.event.CultureEnregistree;
import com.agri.culture.event.CultureSupprimee;
import com.agri.culture.event.EvenementPublisher;
import com.agri.culture.model.Culture;
import com.agri.culture.model.RecolteRef;
import com.agri.culture.repository.CultureRepository;
import com.agri.culture.repository.RecolteRefRepository;
import com.agri.culture.repository.TravailRepository;
import com.agri.culture.web.ChampInvalideException;
import com.agri.culture.web.CultureRequete;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Planification des cultures et suivi de leur statut selon les recoltes. */
@Service
@RequiredArgsConstructor
public class CultureService {

    private static final String SUJET = "cultures";

    private final CultureRepository repo;
    private final TravailRepository travailRepo;
    private final RecolteRefRepository recolteRefRepo;
    private final ParcelleLecteur parcelles;
    private final EvenementPublisher evenements;

    public Culture trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Culture introuvable"));
    }

    @Transactional
    public Culture enregistrer(Long id, CultureRequete r) {
        if (r.dateSemisPrevue() != null && r.dateRecoltePrevue() != null
                && r.dateRecoltePrevue().isBefore(r.dateSemisPrevue())) {
            throw new ChampInvalideException("dateRecoltePrevue", "La récolte doit être après le semis");
        }
        Culture c = id == null ? new Culture() : trouver(id);
        // exploitation-service n'est appele que si la parcelle change
        boolean parcelleModifiee = !r.parcelleId().equals(c.getParcelleId());
        if (parcelleModifiee) {
            c.setParcelleCode(parcelles.lire(r.parcelleId()).code());
            c.setParcelleId(r.parcelleId());
        }
        c.setNomCulture(r.nomCulture().trim());
        c.setVariete(r.variete());
        c.setSaison(r.saison());
        c.setDateSemisPrevue(r.dateSemisPrevue());
        c.setDateRecoltePrevue(r.dateRecoltePrevue());
        c.setStatut(r.statut() == null ? Culture.Statut.PLANIFIEE : r.statut());
        c = repo.save(c);
        if (parcelleModifiee) {
            publierEnregistrement(c);
        }
        return c;
    }

    public void publierEnregistrement(Culture c) {
        evenements.publier(SUJET, c.getId(), new CultureEnregistree(c.getId(), c.getParcelleId()));
    }

    @Transactional
    public void supprimer(Long id) {
        trouver(id);
        if (travailRepo.existsByCultureId(id) || recolteRefRepo.existsByCultureIdAndAnnuleeFalse(id)) {
            throw new IllegalArgumentException("Suppression impossible : des travaux ou récoltes sont liés à cette culture");
        }
        repo.deleteById(id);
        evenements.publier(SUJET, id, new CultureSupprimee(id));
    }

    // ---- Reactions aux evenements des autres services

    /** Une recolte a ete enregistree : la culture passe a RECOLTEE. */
    @Transactional
    public void recolteEnregistree(Long recolteId, Long cultureId) {
        if (recolteRefRepo.existsById(recolteId)) {
            return; // evenement deja traite
        }
        recolteRefRepo.save(new RecolteRef(recolteId, cultureId, false));
        repo.findById(cultureId).ifPresent(c -> c.setStatut(Culture.Statut.RECOLTEE));
    }

    /** Une recolte a ete annulee : s'il n'en reste aucune, la culture repasse EN_COURS. */
    @Transactional
    public void recolteAnnulee(Long recolteId, Long cultureId) {
        recolteRefRepo.saveAndFlush(new RecolteRef(recolteId, cultureId, true));
        if (!recolteRefRepo.existsByCultureIdAndAnnuleeFalse(cultureId)) {
            repo.findById(cultureId).filter(c -> c.getStatut() == Culture.Statut.RECOLTEE)
                    .ifPresent(c -> c.setStatut(Culture.Statut.EN_COURS));
        }
    }

    @Transactional
    public void parcelleModifiee(Long parcelleId, String code) {
        repo.findByParcelleId(parcelleId).forEach(c -> c.setParcelleCode(code));
    }
}
