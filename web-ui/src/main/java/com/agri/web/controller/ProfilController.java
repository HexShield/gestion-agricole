package com.agri.web.controller;

import com.agri.web.api.ApiClient;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Profil de l'utilisateur connecte : informations et changement de mot de passe. */
@Controller
@RequestMapping("/profil")
@RequiredArgsConstructor
public class ProfilController {

    private final ApiClient api;

    @GetMapping
    public String profil() {
        return "profil";
    }

    @PostMapping("/mot-de-passe")
    public String changerMotDePasse(@RequestParam String actuel, @RequestParam String nouveau,
                                    @RequestParam String confirmation, RedirectAttributes ra) {
        if (!nouveau.equals(confirmation)) {
            ra.addFlashAttribute("err", "La confirmation ne correspond pas");
        } else {
            api.modifier("/api/utilisateurs/moi/mot-de-passe", Map.of("actuel", actuel, "nouveau", nouveau));
            ra.addFlashAttribute("ok", "Mot de passe modifié");
        }
        return "redirect:/profil";
    }
}
