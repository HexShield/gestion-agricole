package com.agri.web.controller;

import com.agri.web.api.Annuaire;
import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Culture;
import com.agri.web.model.Travail;
import com.agri.web.model.Utilisateur;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Suivi des travaux agricoles. */
@Controller
@RequestMapping("/travaux")
@RequiredArgsConstructor
public class TravailController {

    private static final String API = "/api/travaux";

    private final ApiClient api;
    private final Annuaire annuaire;

    @GetMapping
    public String list(@RequestParam(required = false) Long edit, Model model) {
        Travail form = new Travail();
        if (edit != null) {
            form = api.lire(API + "/" + edit, Travail.class);
            form.setCultureId(form.getCulture().getId());
        }
        model.addAttribute("form", form);
        return page(model);
    }

    @PostMapping
    public String save(@ModelAttribute("form") Travail form, BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                api.enregistrer(API, form.getId(), form);
                ra.addFlashAttribute("ok", "Travail « " + form.getType().getLabel() + " » enregistré");
                return "redirect:/travaux";
            } catch (ApiException e) {
                e.reporterSur(br);
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id, RedirectAttributes ra) {
        Travail t = api.creer(API + "/" + id + "/terminer", null, Travail.class);
        ra.addFlashAttribute("ok", "« " + t.getType().getLabel() + " » marqué comme terminé");
        return "redirect:/travaux";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        api.supprimer(API, id);
        ra.addFlashAttribute("ok", "Travail supprimé");
        return "redirect:/travaux";
    }

    private String page(Model model) {
        Annuaire.Personnes personnes = annuaire.personnes();
        model.addAttribute("items", api.liste(API, Travail[].class));
        model.addAttribute("cultures", api.liste("/api/cultures", Culture[].class).stream()
                .sorted(Comparator.comparing(Culture::getNomCulture)).toList());
        model.addAttribute("personnes", personnes);
        model.addAttribute("utilisateurs", personnes.actifs());
        model.addAttribute("types", Travail.Type.values());
        model.addAttribute("statuts", Travail.Statut.values());
        return "travaux";
    }
}
