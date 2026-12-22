package com.agri.recolte.service;

import com.agri.recolte.client.CultureDTO;
import com.agri.recolte.client.CultureLecteur;
import com.agri.recolte.event.EvenementPublisher;
import com.agri.recolte.event.RecolteAnnulee;
import com.agri.recolte.event.RecolteEnregistree;
import com.agri.recolte.model.Recolte;
import com.agri.recolte.repository.RecolteRepository;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enregistrement et annulation des recoltes. Le stock et le statut de la culture sont mis a jour
 * par leurs propres services, a la reception des evenements publies ici.
 */
@Service
@RequiredArgsConstructor
public class RecolteService {

    private static final String SUJET = "recoltes";

    private final RecolteRepository repo;
    private final CultureLecteur cultures;
    private final EvenementPublisher evenements;

    @Transactional
    public Recolte enregistrer(Recolte r, String auteur) {
        CultureDTO c = cultures.lire(r.getCultureId());
        if (c.dateSemisPrevue() != null && r.getDate().isBefore(c.dateSemisPrevue())) {
            throw new IllegalArgumentException("La récolte ne peut pas être avant le semis (" + c.dateSemisPrevue() + ")");
        }
        r.setNomCulture(c.nomCulture());
        r.setParcelleCode(c.parcelleCode());
        r.setAuteur(auteur);
        return enregistrerEtPublier(r);
    }

    /** Transaction locale + evenement : 1re etape de la Saga. */
    @Transactional
    public Recolte enregistrerEtPublier(Recolte r) {
        Recolte s = repo.save(r);
        evenements.publier(SUJET, s.getId(), new RecolteEnregistree(s.getId(), s.getCultureId(), s.getNomCulture(),
                s.getQuantite(), s.getUnite().name(), s.getParcelleCode(), s.getAuteur(), s.getDate()));
        return s;
    }

    /** Demande l'annulation ; stock-service repond par AnnulationConfirmee ou AnnulationRefusee. */
    @Transactional
    public Recolte demanderAnnulation(Long id, String auteur) {
        Recolte r = repo.verrouiller(id).orElseThrow(() -> new NoSuchElementException("Récolte introuvable"));
        if (r.getStatut() == Recolte.Statut.ANNULATION_EN_COURS) {
            throw new IllegalArgumentException("L'annulation de cette récolte est déjà en cours");
        }
        r.setStatut(Recolte.Statut.ANNULATION_EN_COURS);
        r.setRefusAnnulation(null);
        evenements.publier(SUJET, id, new RecolteAnnulee(id, r.getCultureId(), r.getNomCulture(),
                r.getQuantite(), r.getUnite().name(), auteur));
        return r;
    }

    /** Le stock a ete retire : la recolte est supprimee. */
    @Transactional
    public void confirmerAnnulation(Long id) {
        repo.verrouiller(id).ifPresent(repo::delete);
    }

    /** Compensation : le stock est insuffisant, la recolte est retablie. */
    @Transactional
    public void refuserAnnulation(Long id, String motif) {
        repo.verrouiller(id).ifPresent(r -> {
            r.setStatut(Recolte.Statut.ENREGISTREE);
            r.setRefusAnnulation(motif);
        });
    }
}
