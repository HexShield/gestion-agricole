package com.agri.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.agri.user.model.Utilisateur;
import com.agri.user.repository.UtilisateurRepository;
import com.agri.user.service.JetonService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Connexion, contenu du jeton et droits sur les comptes. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserServiceTests {

    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository repo;
    @Autowired PasswordEncoder encoder;
    @Autowired JetonService jetons;
    @Autowired JwtDecoder decoder;

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"));
    }

    private Utilisateur ouvrier(boolean actif) {
        Utilisateur u = new Utilisateur("Hamid", "Ouazzani", "hamid", Utilisateur.Role.OUVRIER, "06");
        u.setPassword(encoder.encode("secret1"));
        u.setActif(actif);
        return repo.saveAndFlush(u);
    }

    @Test
    void laConnexionDelivreUnJetonAvecLeRole() throws Exception {
        String corps = login("ADMIN", "admin123").andExpect(status().isOk())
                .andExpect(jsonPath("$.utilisateur.password").doesNotExist()).andReturn().getResponse().getContentAsString();
        var jwt = decoder.decode(JsonPath.read(corps, "$.token"));
        assertEquals("admin", jwt.getSubject());
        assertEquals("ADMIN", jwt.getClaimAsString("role"));
    }

    @Test
    void unMauvaisMotDePasseOuUnCompteDesactiveEstRefuse() throws Exception {
        ouvrier(false);
        login("admin", "faux").andExpect(status().isUnauthorized());
        login("hamid", "secret1").andExpect(status().isUnauthorized());
    }

    @Test
    void unOuvrierVoitLAnnuaireMaisPasLesComptes() throws Exception {
        String jeton = "Bearer " + jetons.creer(ouvrier(true));
        mvc.perform(get("/api/utilisateurs").header("Authorization", jeton)).andExpect(status().isForbidden());
        mvc.perform(get("/api/utilisateurs/annuaire").header("Authorization", jeton)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.username=='hamid')].prenom").value("Hamid"))
                .andExpect(jsonPath("$[*].telephone").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.nullValue())));
        mvc.perform(get("/api/utilisateurs/annuaire")).andExpect(status().isUnauthorized());
    }

    @Test
    void unAdministrateurNePeutPasRetirerSesPropresDroits() throws Exception {
        Utilisateur admin = repo.findByUsernameIgnoreCase("admin").orElseThrow();
        mvc.perform(put("/api/utilisateurs/" + admin.getId()).header("Authorization", "Bearer " + jetons.creer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"prenom\":\"A\",\"nom\":\"B\",\"username\":\"admin\",\"role\":\"OUVRIER\",\"actif\":true}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.champs.role").exists());
    }
}
