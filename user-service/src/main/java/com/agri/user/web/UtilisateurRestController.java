package com.agri.user.web;

import com.agri.user.model.Utilisateur;
import com.agri.user.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/** Comptes (reserves a l'ADMIN, voir SecurityConfig), annuaire de l'equipe et profil personnel. */
@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurRestController {

    public record ChangementMotDePasse(String actuel, String nouveau) {}

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;

    @GetMapping
    public List<UtilisateurDTO> lister() {
        return repo.findAllByOrderByRoleAscPrenomAsc().stream().map(UtilisateurDTO::de).toList();
    }

    /** Noms de l'equipe, pour afficher auteurs et responsables. Accessible a tous les connectes. */
    @GetMapping("/annuaire")
    public List<UtilisateurDTO> annuaire() {
        return repo.findAllByOrderByRoleAscPrenomAsc().stream().map(UtilisateurDTO::sansTelephone).toList();
    }

    @GetMapping("/moi")
    public UtilisateurDTO moi(Authentication auth) {
        return UtilisateurDTO.de(courant(auth));
    }

    @PutMapping("/moi/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(@RequestBody ChangementMotDePasse c, Authentication auth) {
        Utilisateur moi = courant(auth);
        if (c.actuel() == null || !encoder.matches(c.actuel(), moi.getPassword())) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect");
        }
        if (c.nouveau() == null || c.nouveau().length() < 6) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 6 caractères");
        }
        moi.setPassword(encoder.encode(c.nouveau()));
        repo.save(moi);
    }

    @GetMapping("/{id}")
    public UtilisateurDTO lire(@PathVariable Long id) {
        return UtilisateurDTO.de(trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDTO creer(@Valid @RequestBody UtilisateurRequete r) {
        if (repo.existsByUsernameIgnoreCase(r.username())) {
            throw new ChampInvalideException("username", "Cet identifiant est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setUsername(r.username().toLowerCase());
        return enregistrer(u, r, true);
    }

    @PutMapping("/{id}")
    public UtilisateurDTO modifier(@PathVariable Long id, @Valid @RequestBody UtilisateurRequete r, Authentication auth) {
        Utilisateur u = trouver(id);
        if (!u.getUsername().equalsIgnoreCase(r.username())) {
            throw new ChampInvalideException("username", "L'identifiant ne peut pas être modifié");
        }
        if (estMoi(u, auth) && (!r.actif() || r.role() != Utilisateur.Role.ADMIN)) {
            throw new ChampInvalideException("role", "Vous ne pouvez pas retirer vos propres droits d'administrateur");
        }
        return enregistrer(u, r, false);
    }

    @PostMapping("/{id}/actif")
    public UtilisateurDTO basculerActif(@PathVariable Long id, Authentication auth) {
        Utilisateur u = trouver(id);
        if (estMoi(u, auth)) {
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte");
        }
        u.setActif(!u.isActif());
        return UtilisateurDTO.de(repo.save(u));
    }

    private UtilisateurDTO enregistrer(Utilisateur u, UtilisateurRequete r, boolean creation) {
        String mdp = r.motDePasse() == null ? "" : r.motDePasse();
        if ((creation || !mdp.isEmpty()) && mdp.length() < 6) {
            throw new ChampInvalideException("motDePasse", "Au moins 6 caractères");
        }
        u.setPrenom(r.prenom().trim());
        u.setNom(r.nom().trim());
        u.setTelephone(r.telephone());
        u.setRole(r.role());
        u.setActif(r.actif());
        if (!mdp.isEmpty()) {
            u.setPassword(encoder.encode(mdp));
        }
        return UtilisateurDTO.de(repo.save(u));
    }

    private Utilisateur trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Utilisateur introuvable"));
    }

    private Utilisateur courant(Authentication auth) {
        return repo.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("Utilisateur introuvable"));
    }

    private static boolean estMoi(Utilisateur u, Authentication auth) {
        return u.getUsername().equalsIgnoreCase(auth.getName());
    }
}
