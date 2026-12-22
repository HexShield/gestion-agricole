package com.agri.web.controller;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Utilisateur;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final ApiClient api;

    /** Affiche les comptes de demonstration (liste vide si app.demo-data=false). */
    @GetMapping("/login")
    public String login(Model model) {
        List<Utilisateur> comptes;
        try {
            comptes = api.liste("/api/auth/comptes-demo", Utilisateur[].class);
        } catch (ApiException e) {
            comptes = List.of();
        }
        model.addAttribute("comptesDemo", comptes);
        return "login";
    }
}
