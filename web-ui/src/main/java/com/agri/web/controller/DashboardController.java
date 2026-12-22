package com.agri.web.controller;

import com.agri.web.api.Annuaire;
import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.*;
import com.agri.web.security.Connecte;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Tableau de bord : rassemble les donnees de tous les services.
 * Si l'un d'eux est arrete, le reste de la page s'affiche quand meme.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    private final ApiClient api;
    private final Annuaire annuaire;

    @GetMapping("/")
    public String index(@AuthenticationPrincipal Connecte moi, Model model) {
        Set<String> indisponibles = new TreeSet<>();
        List<Exploitation> exploitations = lire("/api/exploitations", Exploitation[].class, "exploitations", indisponibles);
        List<Parcelle> parcelles = lire("/api/parcelles", Parcelle[].class, "exploitations", indisponibles);
        List<Culture> cultures = lire("/api/cultures", Culture[].class, "cultures", indisponibles);
        List<Travail> travaux = lire("/api/travaux", Travail[].class, "cultures", indisponibles);
        List<Recolte> recoltes = lire("/api/recoltes", Recolte[].class, "récoltes", indisponibles);
        List<Stock> stocks = lire("/api/stocks", Stock[].class, "stocks", indisponibles);
        List<MouvementStock> mouvements = lire("/api/stocks/mouvements", MouvementStock[].class, "stocks", indisponibles);

        List<Travail> enAttente = travaux.stream().filter(t -> t.getStatut() != Travail.Statut.TERMINE)
                .sorted(Comparator.comparing(Travail::getDate)).toList();

        int heure = LocalTime.now().getHour();
        model.addAttribute("salutation", heure < 18 ? "Bonjour" : "Bonsoir");
        String jour = LocalDate.now().format(JOUR);
        model.addAttribute("aujourdhui", Character.toUpperCase(jour.charAt(0)) + jour.substring(1));

        model.addAttribute("nbExploitations", exploitations.size());
        model.addAttribute("nbParcelles", parcelles.size());
        model.addAttribute("nbCultures", cultures.stream().filter(c -> c.getStatut() != Culture.Statut.RECOLTEE).count());
        model.addAttribute("nbRecoltes", recoltes.size());
        model.addAttribute("coutTravaux", travaux.stream().filter(t -> t.getCout() != null).mapToDouble(Travail::getCout).sum());
        model.addAttribute("nbRetard", enAttente.stream().filter(Travail::isEnRetard).count());
        model.addAttribute("travaux", enAttente.stream().limit(8).toList());
        model.addAttribute("mesTravaux", enAttente.stream().filter(t -> moi.getName().equals(t.getResponsable())).toList());
        model.addAttribute("stocks", stocks);
        model.addAttribute("activite", mouvements.stream().limit(6).toList());
        model.addAttribute("personnes", annuaire.personnes());
        model.addAttribute("indisponibles", indisponibles);
        return "index";
    }

    private <T> List<T> lire(String uri, Class<T[]> type, String domaine, Set<String> indisponibles) {
        try {
            return api.liste(uri, type);
        } catch (ApiException e) {
            if (e.getStatut() == 401) {
                throw e;
            }
            indisponibles.add(domaine);
            return List.of();
        }
    }
}
