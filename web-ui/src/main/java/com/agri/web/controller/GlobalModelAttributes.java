package com.agri.web.controller;

import com.agri.web.model.Role;
import com.agri.web.model.Utilisateur;
import com.agri.web.security.Connecte;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Ajoute l'utilisateur connecte et ses droits a toutes les pages. */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void ajouter(@AuthenticationPrincipal Connecte connecte, Model model) {
        Utilisateur moi = connecte == null ? null : connecte.utilisateur();
        model.addAttribute("moi", moi);
        model.addAttribute("peutModifier", moi != null && moi.getRole() != Role.OUVRIER);
        model.addAttribute("estAdmin", moi != null && moi.getRole() == Role.ADMIN);
    }
}
