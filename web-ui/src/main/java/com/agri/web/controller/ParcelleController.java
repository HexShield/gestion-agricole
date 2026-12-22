package com.agri.web.controller;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Exploitation;
import com.agri.web.model.Parcelle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parcelles")
@RequiredArgsConstructor
public class ParcelleController {

    private static final String API = "/api/parcelles";

    private final ApiClient api;

    @GetMapping
    public String list(@RequestParam(required = false) Long edit, Model model) {
        Parcelle form = new Parcelle();
        if (edit != null) {
            form = api.lire(API + "/" + edit, Parcelle.class);
            form.setExploitationId(form.getExploitation().getId());
        }
        model.addAttribute("form", form);
        return page(model);
    }

    @PostMapping
    public String save(@ModelAttribute("form") Parcelle form, BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                api.enregistrer(API, form.getId(), form);
                ra.addFlashAttribute("ok", "Parcelle « " + form.getCode() + " » enregistrée");
                return "redirect:/parcelles";
            } catch (ApiException e) {
                e.reporterSur(br);
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        api.supprimer(API, id);
        ra.addFlashAttribute("ok", "Parcelle supprimée");
        return "redirect:/parcelles";
    }

    private String page(Model model) {
        model.addAttribute("items", api.liste(API, Parcelle[].class));
        model.addAttribute("exploitations", api.liste("/api/exploitations", Exploitation[].class));
        return "parcelles";
    }
}
