package com.agri.web.controller;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Culture;
import com.agri.web.model.Parcelle;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Planification des cultures. */
@Controller
@RequestMapping("/cultures")
@RequiredArgsConstructor
public class CultureController {

    private static final String API = "/api/cultures";

    private final ApiClient api;

    @GetMapping
    public String list(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("form", edit != null ? api.lire(API + "/" + edit, Culture.class) : new Culture());
        return page(model);
    }

    @PostMapping
    public String save(@ModelAttribute("form") Culture form, BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                api.enregistrer(API, form.getId(), form);
                ra.addFlashAttribute("ok", "Culture « " + form.getNomCulture() + " » enregistrée");
                return "redirect:/cultures";
            } catch (ApiException e) {
                e.reporterSur(br);
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        api.supprimer(API, id);
        ra.addFlashAttribute("ok", "Culture supprimée");
        return "redirect:/cultures";
    }

    private String page(Model model) {
        model.addAttribute("items", api.liste(API, Culture[].class));
        model.addAttribute("parcelles", api.liste("/api/parcelles", Parcelle[].class).stream()
                .sorted(Comparator.comparing(Parcelle::getCode)).toList());
        model.addAttribute("statuts", Culture.Statut.values());
        return "cultures";
    }
}
