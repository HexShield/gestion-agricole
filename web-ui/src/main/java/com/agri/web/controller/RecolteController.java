package com.agri.web.controller;

import com.agri.web.api.Annuaire;
import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Culture;
import com.agri.web.model.Recolte;
import com.agri.web.model.Unite;
import java.time.LocalDate;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Enregistrement des recoltes (alimente le stock en arriere-plan). */
@Controller
@RequestMapping("/recoltes")
@RequiredArgsConstructor
public class RecolteController {

    private static final String API = "/api/recoltes";

    private final ApiClient api;
    private final Annuaire annuaire;

    @GetMapping
    public String list(Model model) {
        Recolte r = new Recolte();
        r.setDate(LocalDate.now());
        model.addAttribute("form", r);
        return page(model);
    }

    @PostMapping
    public String save(@ModelAttribute("form") Recolte form, BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                api.creer(API, form, Recolte.class);
                ra.addFlashAttribute("ok", "Récolte enregistrée, le stock est mis à jour en arrière-plan");
                return "redirect:/recoltes";
            } catch (ApiException e) {
                e.reporterSur(br);
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        api.supprimer(API, id);
        ra.addFlashAttribute("ok", "Annulation demandée : la récolte disparaît dès que le stock est mis à jour");
        return "redirect:/recoltes";
    }

    private String page(Model model) {
        model.addAttribute("items", api.liste(API, Recolte[].class));
        model.addAttribute("cultures", api.liste("/api/cultures", Culture[].class).stream()
                .sorted(Comparator.comparing(Culture::getNomCulture)).toList());
        model.addAttribute("personnes", annuaire.personnes());
        model.addAttribute("unites", Unite.values());
        return "recoltes";
    }
}
