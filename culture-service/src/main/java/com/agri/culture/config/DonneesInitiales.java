package com.agri.culture.config;

import com.agri.culture.model.Culture;
import com.agri.culture.model.Travail;
import com.agri.culture.repository.CultureRepository;
import com.agri.culture.repository.TravailRepository;
import com.agri.culture.service.CultureService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.stereotype.Component;

/**
 * Donnees de demonstration si la base est vide. Creees avant le demarrage des ecouteurs Kafka
 * (les recoltes recues trouvent leur culture), puis publiees une fois le service demarre.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty("app.demo-data")
public class DonneesInitiales implements SmartInitializingSingleton, ApplicationRunner {

    private final CultureRepository cultureRepo;
    private final TravailRepository travailRepo;
    private final CultureService service;

    private List<Culture> creees = List.of();

    @Override
    public void run(ApplicationArguments args) {
        try {
            creees.forEach(service::publierEnregistrement);
        } catch (KafkaException e) {
            log.warn("Broker injoignable : cultures de demonstration non signalees a exploitation-service", e);
        }
    }

    @Override
    public void afterSingletonsInstantiated() {
        if (cultureRepo.count() > 0) {
            return;
        }
        LocalDate t = LocalDate.now();
        int an = t.getYear();
        String campagne = (t.getMonthValue() >= 9 ? an : an - 1) + "-" + (t.getMonthValue() >= 9 ? an + 1 : an);

        // Identifiants des parcelles : ordre de creation dans exploitation-service
        Culture ble = culture("Blé", "Karim", 1, "AB-01", campagne, t.minusDays(20), t.plusDays(190), Culture.Statut.EN_COURS);
        Culture orge = culture("Orge", "Amira", 2, "AB-02", campagne, t.plusDays(12), t.plusDays(200), Culture.Statut.PLANIFIEE);
        Culture olive = culture("Olive", "Picholine", 3, "AB-03", String.valueOf(an), null, t.minusDays(5), Culture.Statut.EN_COURS);
        Culture tomate = culture("Tomate", "Marmande", 4, "AT-01", String.valueOf(t.minusDays(270).getYear()),
                t.minusDays(270), t.minusDays(140), Culture.Statut.EN_COURS);
        Culture pdt = culture("Pomme de terre", "Spunta", 5, "AT-02", String.valueOf(t.minusDays(300).getYear()),
                t.minusDays(300), t.minusDays(170), Culture.Statut.EN_COURS);
        Culture mandarine = culture("Mandarine", "Nadorcott", 6, "AT-03", campagne, null, t.plusDays(45), Culture.Statut.EN_COURS);
        creees = List.of(ble, orge, olive, tomate, pdt, mandarine);

        travail(pdt, Travail.Type.IRRIGATION, t.minusDays(200), "said", 600, Travail.Statut.TERMINE, "Irrigation par aspersion");
        travail(tomate, Travail.Type.RECOLTE, t.minusDays(150), "khadija", 2600, Travail.Statut.TERMINE, "Cueillette manuelle, 6 ouvriers");
        travail(ble, Travail.Type.LABOUR, t.minusDays(35), "hamid", 1800, Travail.Statut.TERMINE, "Labour profond au tracteur");
        travail(ble, Travail.Type.SEMIS, t.minusDays(20), "hamid", 2400, Travail.Statut.TERMINE, "Semis en ligne, 180 kg/ha");
        travail(olive, Travail.Type.RECOLTE, t.minusDays(8), "said", 4500, Travail.Statut.TERMINE, "Gaulage et ramassage sur filets");
        travail(ble, Travail.Type.FERTILISATION, t.minusDays(3), "khadija", 3100, Travail.Statut.A_FAIRE, "Apport d'azote (urée 46 %)");
        travail(mandarine, Travail.Type.IRRIGATION, t, "said", 350, Travail.Statut.EN_COURS, "Goutte-à-goutte, 2 h par jour");
        travail(olive, Travail.Type.TRAITEMENT, t.plusDays(2), "khadija", 1200, Travail.Statut.A_FAIRE, "Traitement au cuivre après récolte");
        travail(orge, Travail.Type.LABOUR, t.plusDays(5), "hamid", 1500, Travail.Statut.A_FAIRE, "Préparation du sol");
        travail(mandarine, Travail.Type.TRAITEMENT, t.plusDays(7), "khadija", 800, Travail.Statut.A_FAIRE, "Piégeage contre la cératite");
        travail(ble, Travail.Type.DESHERBAGE, t.plusDays(10), "said", 900, Travail.Statut.A_FAIRE, "Désherbage chimique sélectif");
        travail(orge, Travail.Type.SEMIS, t.plusDays(12), "hamid", 2000, Travail.Statut.A_FAIRE, null);
    }

    private Culture culture(String nom, String variete, long parcelleId, String parcelleCode, String saison,
                            LocalDate semis, LocalDate recolte, Culture.Statut statut) {
        Culture c = new Culture();
        c.setNomCulture(nom);
        c.setVariete(variete);
        c.setParcelleId(parcelleId);
        c.setParcelleCode(parcelleCode);
        c.setSaison(saison);
        c.setDateSemisPrevue(semis);
        c.setDateRecoltePrevue(recolte);
        c.setStatut(statut);
        return cultureRepo.save(c);
    }

    private void travail(Culture c, Travail.Type type, LocalDate date, String responsable, double cout,
                         Travail.Statut statut, String description) {
        Travail t = new Travail();
        t.setCulture(c);
        t.setType(type);
        t.setDate(date);
        t.setResponsable(responsable);
        t.setCout(cout);
        t.setStatut(statut);
        t.setDescription(description);
        travailRepo.save(t);
    }
}
