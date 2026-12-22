package com.agri.culture.web;

import com.agri.culture.model.Culture;
import com.agri.culture.repository.CultureRepository;
import com.agri.culture.service.CultureService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cultures")
@RequiredArgsConstructor
public class CultureRestController {

    private final CultureRepository repo;
    private final CultureService service;

    @GetMapping
    public List<Culture> lister() {
        return repo.findAll(Sort.by("dateSemisPrevue"));
    }

    /** Appele aussi par recolte-service (date de semis). */
    @GetMapping("/{id}")
    public Culture lire(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Culture creer(@Valid @RequestBody CultureRequete r) {
        return service.enregistrer(null, r);
    }

    @PutMapping("/{id}")
    public Culture modifier(@PathVariable Long id, @Valid @RequestBody CultureRequete r) {
        return service.enregistrer(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
