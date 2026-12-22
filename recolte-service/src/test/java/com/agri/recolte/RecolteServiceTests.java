package com.agri.recolte;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.agri.recolte.client.CultureClient;
import com.agri.recolte.client.CultureDTO;
import com.agri.recolte.event.*;
import com.agri.recolte.model.Recolte;
import com.agri.recolte.model.Unite;
import com.agri.recolte.repository.RecolteRepository;
import com.agri.recolte.service.RecolteService;
import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import java.time.LocalDate;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.KafkaException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Regles des recoltes et Saga d'annulation, culture-service et Kafka etant simules. */
@SpringBootTest
@AutoConfigureMockMvc
class RecolteServiceTests {

    static final LocalDate SEMIS = LocalDate.now().minusMonths(6);
    static final Request REQUETE = Request.create(Request.HttpMethod.GET, "/", Map.of(), null, null, null);

    @Autowired RecolteService service;
    @Autowired RecolteRepository repo;
    @Autowired AnnulationListener listener;
    @Autowired MockMvc mvc;
    @MockitoBean CultureClient cultures;
    @MockitoBean EvenementPublisher evenements;

    @BeforeEach
    void init() {
        repo.deleteAll();
        when(cultures.getCulture(7L)).thenReturn(new CultureDTO(7L, "Blé", "P1", SEMIS, "EN_COURS"));
    }

    private static Recolte recolte(LocalDate date) {
        Recolte r = new Recolte();
        r.setCultureId(7L);
        r.setDate(date);
        r.setQuantite(1500);
        r.setUnite(Unite.KG);
        return r;
    }

    @Test
    void uneRecolteEstEnregistreeEtPubliee() {
        Recolte r = service.enregistrer(recolte(LocalDate.now()), "hamid");

        verify(evenements).publier("recoltes", r.getId(),
                new RecolteEnregistree(r.getId(), 7L, "Blé", 1500, "KG", "P1", "hamid", LocalDate.now()));
    }

    @Test
    void uneRecolteAvantLeSemisEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> service.enregistrer(recolte(SEMIS.minusDays(1)), "hamid"));
        assertEquals(0, repo.count());
        verifyNoInteractions(evenements);
    }

    @Test
    void siLeBrokerEstArreteRienNEstEnregistre() {
        doThrow(new KafkaException("arret")).when(evenements).publier(any(), any(), any());
        assertThrows(KafkaException.class, () -> service.enregistrer(recolte(LocalDate.now()), "hamid"));
        assertEquals(0, repo.count());
    }

    @Test
    void laRecolteDisparaitQuandLeStockConfirmeLAnnulation() {
        Recolte r = service.enregistrer(recolte(LocalDate.now()), "hamid");
        service.demanderAnnulation(r.getId(), "youssef");
        assertEquals(Recolte.Statut.ANNULATION_EN_COURS, repo.findById(r.getId()).orElseThrow().getStatut());
        assertThrows(IllegalArgumentException.class, () -> service.demanderAnnulation(r.getId(), "youssef"));

        listener.surConfirmation(new AnnulationConfirmee(r.getId(), 7L));
        assertEquals(0, repo.count());
    }

    @Test
    void laRecolteEstRetablieQuandLeStockRefuseLAnnulation() {
        Recolte r = service.enregistrer(recolte(LocalDate.now()), "hamid");
        service.demanderAnnulation(r.getId(), "youssef");

        listener.surRefus(new AnnulationRefusee(r.getId(), "Stock insuffisant"));

        Recolte retablie = repo.findById(r.getId()).orElseThrow();
        assertEquals(Recolte.Statut.ENREGISTREE, retablie.getStatut());
        assertEquals("Stock insuffisant", retablie.getRefusAnnulation());
    }

    @Test
    void uneCultureInexistanteOuUnServiceArreteDonnentUnMessageClair() throws Exception {
        String corps = "{\"cultureId\":8,\"date\":\"" + LocalDate.now() + "\",\"quantite\":5,\"unite\":\"KG\"}";
        var ouvrier = jwt().authorities(new SimpleGrantedAuthority("ROLE_OUVRIER"));

        when(cultures.getCulture(8L)).thenThrow(new FeignException.NotFound("404", REQUETE, null, null));
        mvc.perform(post("/api/recoltes").contentType(MediaType.APPLICATION_JSON).content(corps).with(ouvrier))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Culture introuvable"));

        reset(cultures);
        when(cultures.getCulture(8L)).thenThrow(new RetryableException(-1, "arret", Request.HttpMethod.GET, (Date) null, REQUETE));
        mvc.perform(post("/api/recoltes").contentType(MediaType.APPLICATION_JSON).content(corps).with(ouvrier))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Service des cultures temporairement indisponible"));
    }

    @Test
    void unOuvrierPeutSaisirMaisPasAnnuler() throws Exception {
        var ouvrier = jwt().authorities(new SimpleGrantedAuthority("ROLE_OUVRIER"));
        mvc.perform(delete("/api/recoltes/1").with(ouvrier)).andExpect(status().isForbidden());
        String futur = "{\"cultureId\":7,\"date\":\"" + LocalDate.now().plusDays(1) + "\",\"quantite\":5,\"unite\":\"KG\"}";
        mvc.perform(post("/api/recoltes").contentType(MediaType.APPLICATION_JSON).content(futur).with(ouvrier))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.champs.date").exists());
        assertThrows(NoSuchElementException.class, () -> service.demanderAnnulation(999L, "youssef"));
    }
}
