package com.agri.web.controller;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Role;
import com.agri.web.model.Utilisateur;
import com.agri.web.model.UtilisateurForm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Gestion des comptes (reservee a l'administrateur, voir SecurityConfig). */
@Controller
@RequestMapping("/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private static final String API = "/api/utilisateurs";

    private final ApiClient api;

    @GetMapping
    public String list(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("form", edit != null
                ? UtilisateurForm.de(api.lire(API + "/" + edit, Utilisateur.class)) : new UtilisateurForm());
        return page(model);
    }

    @PostMapping
    public String save(@ModelAttribute("form") UtilisateurForm form, BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                api.enregistrer(API, form.getId(), form);
                ra.addFlashAttribute("ok", "Compte de " + form.getPrenom() + " " + form.getNom()
                        + (form.getId() == null ? " créé" : " mis à jour"));
                return "redirect:/utilisateurs";
            } catch (ApiException e) {
                e.reporterSur(br);
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/actif")
    public String basculerActif(@PathVariable Long id, RedirectAttributes ra) {
        Utilisateur u = api.creer(API + "/" + id + "/actif", null, Utilisateur.class);
        ra.addFlashAttribute("ok", "Compte de " + u.getNomComplet() + (u.isActif() ? " activé" : " désactivé"));
        return "redirect:/utilisateurs";
    }

    private String page(Model model) {
        model.addAttribute("items", api.liste(API, Utilisateur[].class));
        model.addAttribute("roles", Role.values());
        return "utilisateurs";
    }
}
