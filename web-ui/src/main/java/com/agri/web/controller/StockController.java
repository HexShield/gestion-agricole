package com.agri.web.controller;

import com.agri.web.api.Annuaire;
import com.agri.web.api.ApiClient;
import com.agri.web.model.MouvementStock;
import com.agri.web.model.Stock;
import com.agri.web.model.Unite;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Gestion des stocks de production. */
@Controller
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {

    private record Mouvement(String produit, Unite unite, MouvementStock.Type type, double quantite, String motif) {}

    private final ApiClient api;
    private final Annuaire annuaire;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", api.liste("/api/stocks", Stock[].class));
        model.addAttribute("mouvements", api.liste("/api/stocks/mouvements", MouvementStock[].class));
        model.addAttribute("personnes", annuaire.personnes());
        model.addAttribute("types", MouvementStock.Type.values());
        model.addAttribute("unites", Unite.values());
        return "stocks";
    }

    @PostMapping("/mouvement")
    public String mouvement(@RequestParam String produit,
                            @RequestParam(defaultValue = "KG") Unite unite,
                            @RequestParam MouvementStock.Type type,
                            @RequestParam double quantite,
                            @RequestParam(required = false) String motif,
                            RedirectAttributes ra) {
        api.creer("/api/stocks/mouvements", new Mouvement(produit, unite, type, quantite, motif), Stock.class);
        ra.addFlashAttribute("ok", type.getLabel() + " de stock enregistrée");
        return "redirect:/stocks";
    }
}
