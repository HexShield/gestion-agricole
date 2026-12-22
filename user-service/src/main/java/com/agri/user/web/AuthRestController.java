package com.agri.user.web;

import com.agri.user.model.Utilisateur;
import com.agri.user.repository.UtilisateurRepository;
import com.agri.user.service.JetonService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

/** Connexion : verifie les identifiants et delivre un jeton JWT. Seule API accessible sans jeton. */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    public record Connexion(String username, String password) {}

    public record Jeton(String token, UtilisateurDTO utilisateur) {}

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository repo;
    private final JetonService jetons;

    @Value("${app.demo-data:false}")
    private boolean demo;

    @PostMapping("/login")
    public Jeton login(@RequestBody Connexion c) {
        Authentication auth = authenticationManager.authenticate(UsernamePasswordAuthenticationToken
                .unauthenticated(c.username() == null ? "" : c.username(), c.password()));
        Utilisateur u = repo.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
        return new Jeton(jetons.creer(u), UtilisateurDTO.de(u));
    }

    /** Comptes proposes sur la page de connexion, uniquement en mode demonstration. */
    @GetMapping("/comptes-demo")
    public List<UtilisateurDTO> comptesDemo() {
        return demo ? repo.findByActifTrueOrderByPrenomAsc().stream().map(UtilisateurDTO::sansTelephone).toList()
                : List.of();
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> refus(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "message", "Identifiant ou mot de passe incorrect, ou compte désactivé", "champs", Map.of()));
    }
}
