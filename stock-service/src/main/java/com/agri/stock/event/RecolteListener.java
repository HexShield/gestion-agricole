package com.agri.stock.event;

import com.agri.stock.model.MouvementStock;
import com.agri.stock.model.Unite;
import com.agri.stock.repository.MouvementStockRepository;
import com.agri.stock.service.StockService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Reagit aux recoltes : entree en stock, ou retrait lors d'une annulation (Saga). */
@Slf4j
@Component
@RequiredArgsConstructor
@KafkaListener(topics = "recoltes", groupId = "stock-service")
public class RecolteListener {

    private final StockService stockService;
    private final MouvementStockRepository mouvementRepo;
    private final EvenementPublisher evenements;

    @KafkaHandler
    public void surRecolte(RecolteEnregistree e) {
        String reference = "RECOLTE-" + e.recolteId();
        if (mouvementRepo.existsByReference(reference)) {
            return; // evenement deja traite
        }
        LocalDateTime quand = e.date().isBefore(LocalDate.now())
                ? e.date().atTime(LocalTime.of(17, 0)) : LocalDateTime.now();
        stockService.mouvement(e.produit(), Unite.valueOf(e.unite()), MouvementStock.Type.ENTREE, e.quantite(),
                "Récolte parcelle " + e.parcelleCode(), e.auteur(), quand, reference);
        log.info("Stock alimente par la recolte #{} : {} {} de {}", e.recolteId(), e.quantite(), e.unite(), e.produit());
    }

    /** Retire la quantite si possible ; sinon publie AnnulationRefusee (pas de stock negatif). */
    @KafkaHandler
    public void surAnnulation(RecolteAnnulee e) {
        String reference = "ANNULATION-" + e.recolteId();
        if (!mouvementRepo.existsByReference(reference)) {
            try {
                stockService.mouvement(e.produit(), Unite.valueOf(e.unite()), MouvementStock.Type.SORTIE, e.quantite(),
                        "Annulation récolte #" + e.recolteId(), e.auteur(), LocalDateTime.now(), reference);
            } catch (IllegalArgumentException refus) {
                log.info("Annulation de la recolte #{} refusee : {}", e.recolteId(), refus.getMessage());
                evenements.publier("annulations", e.recolteId(), new AnnulationRefusee(e.recolteId(), refus.getMessage()));
                return;
            }
        }
        evenements.publier("annulations", e.recolteId(), new AnnulationConfirmee(e.recolteId(), e.cultureId()));
    }
}
