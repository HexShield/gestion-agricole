package com.agri.recolte.web;

import com.agri.recolte.model.Recolte;
import com.agri.recolte.model.Unite;
import com.agri.recolte.repository.RecolteRepository;
import com.agri.recolte.service.RecolteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recoltes")
@RequiredArgsConstructor
public class RecolteRestController {

    public record RecolteRequete(
            @NotNull(message = "La culture est obligatoire") Long cultureId,
            @NotNull(message = "La date est obligatoire")
            @PastOrPresent(message = "Une récolte ne peut pas être dans le futur") LocalDate date,
            @NotNull(message = "La quantité est obligatoire")
            @Positive(message = "La quantité doit être positive") Double quantite,
            @NotNull(message = "L'unité est obligatoire") Unite unite,
            String qualite) {}

    private final RecolteRepository repo;
    private final RecolteService service;

    @GetMapping
    public List<Recolte> lister() {
        return repo.findAllByOrderByDateDescIdDesc();
    }

    @GetMapping("/{id}")
    public Recolte lire(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Récolte introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Recolte enregistrer(@Valid @RequestBody RecolteRequete q, Authentication auth) {
        Recolte r = new Recolte();
        r.setCultureId(q.cultureId());
        r.setDate(q.date());
        r.setQuantite(q.quantite());
        r.setUnite(q.unite());
        r.setQualite(q.qualite());
        return service.enregistrer(r, auth.getName());
    }

    /** 202 : l'annulation est demandee, son resultat depend du stock disponible. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Recolte annuler(@PathVariable Long id, Authentication auth) {
        return service.demanderAnnulation(id, auth.getName());
    }
}
