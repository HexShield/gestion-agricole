package com.agri.stock.web;

import com.agri.stock.model.MouvementStock;
import com.agri.stock.model.Stock;
import com.agri.stock.model.Unite;
import com.agri.stock.repository.MouvementStockRepository;
import com.agri.stock.repository.StockRepository;
import com.agri.stock.service.StockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockRestController {

    public record MouvementDTO(String produit, Unite unite, MouvementStock.Type type,
                               @NotNull(message = "La quantité est obligatoire") Double quantite, String motif) {}

    private final StockRepository repo;
    private final MouvementStockRepository mouvementRepo;
    private final StockService service;

    @GetMapping
    public List<Stock> lister() {
        return repo.findAll(Sort.by("produit"));
    }

    @GetMapping("/mouvements")
    public List<MouvementStock> derniersMouvements() {
        return mouvementRepo.findTop20ByOrderByDateDesc();
    }

    @PostMapping("/mouvements")
    @ResponseStatus(HttpStatus.CREATED)
    public Stock mouvement(@Valid @RequestBody MouvementDTO m, Authentication auth) {
        return service.mouvement(m.produit(), m.unite(), m.type(), m.quantite(), m.motif(),
                auth.getName(), LocalDateTime.now(), null);
    }
}
