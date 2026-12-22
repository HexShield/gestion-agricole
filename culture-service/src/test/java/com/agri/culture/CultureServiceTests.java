package com.agri.culture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.agri.culture.client.ParcelleClient;
import com.agri.culture.client.ParcelleDTO;
import com.agri.culture.event.*;
import com.agri.culture.model.Culture;
import com.agri.culture.model.Travail;
import com.agri.culture.repository.*;
import com.agri.culture.service.CultureService;
import com.agri.culture.service.TravailService;
import com.agri.culture.web.CultureRequete;
import com.agri.culture.web.TravailRequete;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Regles des cultures et travaux, exploitation-service et Kafka etant simules. */
@SpringBootTest
class CultureServiceTests {

    @Autowired CultureService service;
    @Autowired TravailService travaux;
    @Autowired CultureRepository cultureRepo;
    @Autowired TravailRepository travailRepo;
    @Autowired RecolteRefRepository recolteRefRepo;
    @Autowired EvenementsListener listener;
    @MockitoBean ParcelleClient parcelles;
    @MockitoBean EvenementPublisher evenements;

    Culture ble;

    @BeforeEach
    void init() {
        travailRepo.deleteAll();
        recolteRefRepo.deleteAll();
        cultureRepo.deleteAll();
        when(parcelles.getParcelle(1L)).thenReturn(new ParcelleDTO(1L, "P1"));
        ble = service.enregistrer(null, requete(null, null));
    }

    private static CultureRequete requete(LocalDate semis, LocalDate recolte) {
        return new CultureRequete("Blé", null, null, semis, recolte, Culture.Statut.EN_COURS, 1L);
    }

    private Culture.Statut statut() {
        return cultureRepo.findById(ble.getId()).orElseThrow().getStatut();
    }

    private void recolter(long recolteId) {
        listener.surRecolte(new RecolteEnregistree(recolteId, ble.getId(), "Blé", 10, "KG", "P1", "hamid", LocalDate.now()));
    }

    private void annuler(long recolteId) {
        listener.surAnnulation(new AnnulationConfirmee(recolteId, ble.getId()));
    }

    @Test
    void laParcelleEstVerifieePuisLaCulturePubliee() {
        assertEquals("P1", ble.getParcelleCode());
        verify(evenements).publier("cultures", ble.getId(), new CultureEnregistree(ble.getId(), 1L));

        service.enregistrer(ble.getId(), requete(null, null)); // parcelle inchangee : pas de nouvel appel
        verify(parcelles, times(1)).getParcelle(1L);
    }

    @Test
    void laRecolteDoitEtreApresLeSemis() {
        LocalDate t = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> service.enregistrer(null, requete(t, t.minusDays(1))));
    }

    @Test
    void laCultureRepasseEnCoursQuandSaDerniereRecolteEstAnnulee() {
        recolter(1);
        recolter(2);
        assertEquals(Culture.Statut.RECOLTEE, statut());
        annuler(1);
        assertEquals(Culture.Statut.RECOLTEE, statut());
        annuler(2);
        assertEquals(Culture.Statut.EN_COURS, statut());
    }

    @Test
    void uneAnnulationRecueAvantSaRecolteEstPriseEnCompte() {
        annuler(1);
        recolter(1);
        assertEquals(Culture.Statut.EN_COURS, statut());
    }

    @Test
    void uneCultureAvecRecolteOuTravailNePeutPasEtreSupprimee() {
        recolter(1);
        assertThrows(IllegalArgumentException.class, () -> service.supprimer(ble.getId()));
        annuler(1);
        Travail t = travail("hamid");
        assertThrows(IllegalArgumentException.class, () -> service.supprimer(ble.getId()));
        travaux.supprimer(t.getId());
        service.supprimer(ble.getId());
        verify(evenements).publier("cultures", ble.getId(), new CultureSupprimee(ble.getId()));
    }

    @Test
    void unOuvrierNeTermineQueSesTravaux() {
        Travail t = travail("hamid");
        assertThrows(AccessDeniedException.class, () -> travaux.terminer(t.getId(), "said", false));
        assertEquals(Travail.Statut.TERMINE, travaux.terminer(t.getId(), "hamid", false).getStatut());
        assertEquals(Travail.Statut.TERMINE, travaux.terminer(travail("hamid").getId(), "youssef", true).getStatut());
    }

    @Test
    void leCodeDeLaParcelleSuitLesEvenements() {
        listener.surParcelle(new ParcelleModifiee(1L, "NOUVEAU"));
        assertEquals("NOUVEAU", cultureRepo.findById(ble.getId()).orElseThrow().getParcelleCode());
    }

    private Travail travail(String responsable) {
        return travaux.enregistrer(null, new TravailRequete(Travail.Type.LABOUR, LocalDate.now(), null, responsable,
                null, null, ble.getId()));
    }
}
