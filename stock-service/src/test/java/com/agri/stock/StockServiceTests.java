package com.agri.stock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.agri.stock.event.*;
import com.agri.stock.model.MouvementStock.Type;
import com.agri.stock.model.Stock;
import com.agri.stock.model.Unite;
import com.agri.stock.repository.MouvementStockRepository;
import com.agri.stock.repository.StockRepository;
import com.agri.stock.service.StockService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Regles du stock (unites, pas de stock negatif) et reactions aux evenements de recolte-service. */
@SpringBootTest
@AutoConfigureMockMvc
class StockServiceTests {

    @Autowired StockService service;
    @Autowired StockRepository stockRepo;
    @Autowired MouvementStockRepository mouvementRepo;
    @Autowired RecolteListener listener;
    @Autowired MockMvc mvc;
    @MockitoBean EvenementPublisher evenements;

    @BeforeEach
    void vider() {
        mouvementRepo.deleteAll();
        stockRepo.deleteAll();
    }

    private void mouvement(Type type, double qte, Unite unite) {
        service.mouvement("Blé", unite, type, qte, null, "anas", LocalDateTime.now(), null);
    }

    private double quantite() {
        return stockRepo.findAll().getFirst().getQuantite();
    }

    private static RecolteEnregistree recolte(double qte) {
        return new RecolteEnregistree(1L, 7L, "blé", qte, "KG", "P1", "hamid", LocalDate.now());
    }

    private static RecolteAnnulee annulation(double qte) {
        return new RecolteAnnulee(1L, 7L, "Blé", qte, "KG", "youssef");
    }

    @Test
    void lesUnitesSontConvertiesDansLUniteDuStock() {
        mouvement(Type.ENTREE, 2, Unite.TONNE);
        listener.surRecolte(recolte(500));

        Stock s = stockRepo.findAll().getFirst();
        assertEquals(Unite.TONNE, s.getUnite());
        assertEquals(2.5, s.getQuantite(), 1e-6);
    }

    @Test
    void uneSortieSuperieureAuStockEstRefusee() {
        mouvement(Type.ENTREE, 100, Unite.KG);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> mouvement(Type.SORTIE, 101, Unite.KG));
        assertTrue(ex.getMessage().contains("Stock insuffisant"));
        assertEquals(100, quantite(), 1e-6);
    }

    @Test
    void uneSortieDUnProduitInconnuEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> mouvement(Type.SORTIE, 1, Unite.KG));
        assertEquals(0, stockRepo.count());
    }

    @Test
    void unEvenementRecuDeuxFoisNEstAppliqueQuUneFois() {
        listener.surRecolte(recolte(300));
        listener.surRecolte(recolte(300));
        assertEquals(300, quantite(), 1e-6);

        listener.surAnnulation(annulation(300));
        listener.surAnnulation(annulation(300));
        assertEquals(0, quantite(), 1e-6);
        assertEquals(2, mouvementRepo.count());
        verify(evenements, times(2)).publier("annulations", 1L, new AnnulationConfirmee(1L, 7L));
    }

    @Test
    void uneAnnulationEstRefuseeSiLeProduitEstDejaVendu() {
        listener.surRecolte(recolte(300));
        mouvement(Type.SORTIE, 200, Unite.KG);

        listener.surAnnulation(annulation(300));

        assertEquals(100, quantite(), 1e-6);
        verify(evenements).publier(eq("annulations"), eq(1L), any(AnnulationRefusee.class));
    }

    @Test
    void seulUnGestionnairePeutSaisirUnMouvement() throws Exception {
        String corps = "{\"produit\":\"Orge\",\"unite\":\"KG\",\"type\":\"ENTREE\",\"quantite\":10}";

        mvc.perform(get("/api/stocks")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/stocks/mouvements").contentType(MediaType.APPLICATION_JSON).content(corps)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OUVRIER")))).andExpect(status().isForbidden());
        mvc.perform(post("/api/stocks/mouvements").contentType(MediaType.APPLICATION_JSON).content(corps)
                .with(jwt().jwt(j -> j.subject("youssef")).authorities(new SimpleGrantedAuthority("ROLE_GESTIONNAIRE"))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.quantite").value(10));
        assertEquals("youssef", mouvementRepo.findAll().getFirst().getAuteur());
    }
}
