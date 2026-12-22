package com.agri.stock.config;

import static com.agri.stock.model.MouvementStock.Type.*;

import com.agri.stock.model.MouvementStock;
import com.agri.stock.model.Unite;
import com.agri.stock.repository.MouvementStockRepository;
import com.agri.stock.service.StockService;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Donnees de demonstration si la base est vide. Les entrees portent la reference des recoltes de
 * demonstration de recolte-service : ses evenements ne les ajoutent donc pas une seconde fois.
 * S'execute avant le demarrage des ecouteurs Kafka.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty("app.demo-data")
public class DonneesInitiales implements SmartInitializingSingleton {

    private final MouvementStockRepository mouvementRepo;
    private final StockService service;

    @Override
    public void afterSingletonsInstantiated() {
        if (mouvementRepo.count() > 0) {
            return;
        }
        recolte(1, "Pomme de terre", 22, Unite.TONNE, "AT-02", "hamid", 172);
        recolte(2, "Tomate", 5, Unite.TONNE, "AT-01", "khadija", 150);
        recolte(3, "Tomate", 4.2, Unite.TONNE, "AT-01", "khadija", 130);
        recolte(4, "Olive", 4800, Unite.KG, "AB-03", "said", 8);
        recolte(5, "Olive", 3200, Unite.KG, "AB-03", "said", 3);

        sortie("Pomme de terre", 15, Unite.TONNE, "Vente — marché de gros de Meknès", "youssef", 160);
        sortie("Pomme de terre", 30, Unite.QUINTAL, "Consommation interne", "fatima", 90);
        sortie("Tomate", 6.5, Unite.TONNE, "Vente — coopérative Saïss", "fatima", 125);
        sortie("Olive", 3000, Unite.KG, "Livraison à l'huilerie", "youssef", 2);
    }

    private void recolte(int id, String produit, double qte, Unite unite, String parcelle, String par, int joursAvant) {
        mouvement(produit, unite, ENTREE, qte, "Récolte parcelle " + parcelle, par, joursAvant, LocalTime.of(17, 0), "RECOLTE-" + id);
    }

    private void sortie(String produit, double qte, Unite unite, String motif, String par, int joursAvant) {
        mouvement(produit, unite, SORTIE, qte, motif, par, joursAvant, LocalTime.of(10, 30), null);
    }

    private void mouvement(String produit, Unite unite, MouvementStock.Type type, double qte, String motif,
                           String par, int joursAvant, LocalTime heure, String reference) {
        service.mouvement(produit, unite, type, qte, motif, par, LocalDate.now().minusDays(joursAvant).atTime(heure), reference);
    }
}
