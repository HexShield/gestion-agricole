package com.agri.web.controller;

import com.agri.web.api.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Affiche les erreurs des services et de saisie sous forme de message, au lieu d'une page 400 / 500. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public String api(ApiException e, HttpServletRequest req, RedirectAttributes ra) {
        if (e.getStatut() == 401) { // jeton expire : nouvelle connexion
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();
            return "redirect:/login?expiree";
        }
        return retour(req, ra, e.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String manquant(MissingServletRequestParameterException e, HttpServletRequest req, RedirectAttributes ra) {
        return retour(req, ra, "Champ obligatoire manquant : " + e.getParameterName());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String invalide(MethodArgumentTypeMismatchException e, HttpServletRequest req, RedirectAttributes ra) {
        return retour(req, ra, "Valeur invalide pour le champ : " + e.getName());
    }

    /**
     * Apres un envoi de formulaire : retour a la page d'origine. Apres un affichage en echec : tableau de bord,
     * qui s'affiche meme si des services sont arretes (sinon la page en panne se redirigerait vers elle-meme).
     */
    private String retour(HttpServletRequest req, RedirectAttributes ra, String message) {
        ra.addFlashAttribute("err", message);
        String page = "/";
        String referer = req.getHeader("Referer");
        if (referer != null && !"GET".equals(req.getMethod())) {
            try {
                String path = URI.create(referer).getPath();
                if (path != null && path.startsWith("/") && !path.startsWith("//")) page = path;
            } catch (IllegalArgumentException ignored) {
                // referer mal forme : retour a l'accueil
            }
        }
        return "redirect:" + page;
    }
}
