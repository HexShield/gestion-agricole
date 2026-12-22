package com.agri.culture.web;

import com.agri.culture.model.Travail;
import com.agri.culture.repository.TravailRepository;
import com.agri.culture.service.TravailService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travaux")
@RequiredArgsConstructor
public class TravailRestController {

    private final TravailRepository repo;
    private final TravailService service;

    @GetMapping
    public List<Travail> lister() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "date"));
    }

    @GetMapping("/{id}")
    public Travail lire(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Travail creer(@Valid @RequestBody TravailRequete r) {
        return service.enregistrer(null, r);
    }

    @PutMapping("/{id}")
    public Travail modifier(@PathVariable Long id, @Valid @RequestBody TravailRequete r) {
        return service.enregistrer(id, r);
    }

    @PostMapping("/{id}/terminer")
    public Travail terminer(@PathVariable Long id, Authentication auth) {
        boolean gestionnaire = auth.getAuthorities().stream()
                .anyMatch(a -> Set.of("ROLE_ADMIN", "ROLE_GESTIONNAIRE").contains(a.getAuthority()));
        return service.terminer(id, auth.getName(), gestionnaire);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
