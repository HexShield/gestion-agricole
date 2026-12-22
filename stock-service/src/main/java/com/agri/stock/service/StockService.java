package com.agri.stock.service;

import com.agri.stock.model.MouvementStock;
import com.agri.stock.model.Stock;
import com.agri.stock.model.Unite;
import com.agri.stock.repository.MouvementStockRepository;
import com.agri.stock.repository.StockRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestion des stocks de production : entrees, sorties et historique. */
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepo;
    private final MouvementStockRepository mouvementRepo;

    /**
     * Enregistre un mouvement de stock. La quantite saisie (dans {@code unite}) est convertie
     * dans l'unite du stock. Un nouveau produit est cree dans l'unite saisie.
     * @param auteur    identifiant de l'utilisateur (lu dans le jeton JWT ou dans l'evenement)
     * @param reference origine du mouvement (ex. RECOLTE-12), null pour une saisie manuelle
     * @throws IllegalArgumentException si la saisie est invalide ou le stock insuffisant
     */
    @Transactional
    public Stock mouvement(String produit, Unite unite, MouvementStock.Type type, double quantite, String motif,
                           String auteur, LocalDateTime date, String reference) {
        if (produit == null || produit.isBlank()) {
            throw new IllegalArgumentException("Le produit est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type de mouvement est obligatoire");
        }
        if (!(quantite > 0) || Double.isInfinite(quantite)) {
            throw new IllegalArgumentException("La quantité doit être un nombre positif");
        }
        Unite saisie = unite != null ? unite : Unite.KG;
        Stock stock = stockRepo.findByProduitIgnoreCase(produit.trim()).orElseGet(() -> {
            Stock s = new Stock();
            s.setProduit(produit.trim());
            s.setUnite(saisie);
            return s;
        });
        double qte = arrondi(saisie.convertir(quantite, stock.getUnite()));

        if (type == MouvementStock.Type.SORTIE) {
            if (stock.getId() == null) {
                throw new IllegalArgumentException("Le produit « " + produit.trim() + " » n'existe pas en stock");
            }
            if (stock.getQuantite() + 1e-9 < qte) {
                throw new IllegalArgumentException("Stock insuffisant pour " + stock.getProduit()
                        + " : disponible " + format(stock.getQuantite()) + " " + stock.getUnite().getLabel()
                        + ", demandé " + format(qte) + " " + stock.getUnite().getLabel());
            }
            stock.setQuantite(arrondi(stock.getQuantite() - qte));
        } else {
            stock.setQuantite(arrondi(stock.getQuantite() + qte));
        }
        stock = stockRepo.save(stock);

        MouvementStock m = new MouvementStock();
        m.setStock(stock);
        m.setType(type);
        m.setQuantite(qte);
        m.setMotif(motif == null || motif.isBlank() ? null : motif.trim());
        m.setAuteur(auteur);
        m.setDate(date != null ? date : LocalDateTime.now());
        m.setReference(reference);
        mouvementRepo.save(m);
        return stock;
    }

    private static double arrondi(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }

    private static String format(double v) {
        return String.format("%.2f", v);
    }
}
