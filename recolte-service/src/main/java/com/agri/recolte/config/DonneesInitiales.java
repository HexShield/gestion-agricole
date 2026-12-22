package com.agri.recolte.config;

import com.agri.recolte.model.Recolte;
import com.agri.recolte.model.Unite;
import com.agri.recolte.repository.RecolteRepository;
import com.agri.recolte.service.RecolteService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Donnees de demonstration si la base est vide, publiees comme de vraies saisies.
 * Les identifiants de cultures correspondent aux donnees de demonstration de culture-service.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty("app.demo-data")
public class DonneesInitiales implements ApplicationRunner {

    private final RecolteRepository repo;
    private final RecolteService service;
    private final TransactionTemplate transaction;

    @Override
    public void run(ApplicationArguments args) {
        if (repo.count() > 0) {
            return;
        }
        try {
            transaction.executeWithoutResult(t -> {
                recolte(5, "Pomme de terre", "AT-02", 172, 22, Unite.TONNE, "1er choix", "hamid");
                recolte(4, "Tomate", "AT-01", 150, 5, Unite.TONNE, "Extra", "khadija");
                recolte(4, "Tomate", "AT-01", 130, 4.2, Unite.TONNE, "2e choix", "khadija");
                recolte(3, "Olive", "AB-03", 8, 4800, Unite.KG, "Extra", "said");
                recolte(3, "Olive", "AB-03", 3, 3200, Unite.KG, "1er choix", "said");
            });
        } catch (KafkaException e) {
            log.warn("Broker injoignable : recoltes de demonstration non creees, nouvel essai au prochain demarrage", e);
        }
    }

    private void recolte(long cultureId, String produit, String parcelle, int joursAvant, double qte, Unite unite,
                         String qualite, String par) {
        Recolte r = new Recolte();
        r.setCultureId(cultureId);
        r.setNomCulture(produit);
        r.setParcelleCode(parcelle);
        r.setDate(LocalDate.now().minusDays(joursAvant));
        r.setQuantite(qte);
        r.setUnite(unite);
        r.setQualite(qualite);
        r.setAuteur(par);
        service.enregistrerEtPublier(r);
    }
}
