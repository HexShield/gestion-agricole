package com.agri.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Role;
import com.agri.web.model.Utilisateur;
import com.agri.web.security.Connecte;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Comportement de l'interface quand les services repondent par une erreur ou sont arretes. */
@SpringBootTest
@AutoConfigureMockMvc
class WebUiTests {

    @Autowired MockMvc mvc;
    @MockitoBean ApiClient api;

    private static Authentication gestionnaire() {
        Utilisateur u = new Utilisateur();
        u.setId(2L);
        u.setPrenom("Youssef");
        u.setNom("El Amrani");
        u.setUsername("youssef");
        u.setRole(Role.GESTIONNAIRE);
        return UsernamePasswordAuthenticationToken.authenticated(new Connecte(u, "jeton"), null,
                List.of(new SimpleGrantedAuthority("ROLE_GESTIONNAIRE")));
    }

    @Test
    void leTableauDeBordSAfficheMemeSiLesServicesSontArretes() throws Exception {
        when(api.liste(anyString(), any())).thenThrow(new ApiException(503, "arret", null));
        mvc.perform(get("/").with(authentication(gestionnaire()))).andExpect(status().isOk())
                .andExpect(content().string(containsString("cultures, exploitations, récoltes, stocks")));
        mvc.perform(get("/stocks").header("Referer", "http://localhost/stocks").with(authentication(gestionnaire())))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void uneErreurDuServiceSAfficheSousLeChamp() throws Exception {
        org.mockito.Mockito.doThrow(new ApiException(400, "x", Map.of("nom", "Le nom est obligatoire")))
                .when(api).enregistrer(anyString(), any(), any());
        mvc.perform(post("/exploitations").param("nom", "").with(csrf()).with(authentication(gestionnaire())))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Le nom est obligatoire")));
    }

    @Test
    void unJetonExpireRenvoieALaConnexion() throws Exception {
        when(api.liste(anyString(), any())).thenThrow(new ApiException(401, "expire", null));
        mvc.perform(get("/").with(authentication(gestionnaire()))).andExpect(redirectedUrl("/login?expiree"));
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/login")).andExpect(status().isOk());
    }
}
