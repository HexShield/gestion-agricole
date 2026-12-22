package com.agri.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Sans jeton valide, seule la connexion passe (404 ici : pas de route vers user-service dans le test). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewaySecurityTests {

    @LocalServerPort int port;

    private int statut(String chemin, String... entetes) throws Exception {
        HttpRequest.Builder r = HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin));
        if (entetes.length > 0) r.headers(entetes);
        return HttpClient.newHttpClient().send(r.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test
    void lesRequetesSansJetonValideSontRejetees() throws Exception {
        assertEquals(401, statut("/api/stocks"));
        assertEquals(401, statut("/api/stocks", "Authorization", "Bearer faux"));
        assertEquals(404, statut("/api/auth/login"));
    }

    @Test
    void unServiceArreteDonne503() throws Exception {
        assertEquals(503, statut("/api/auth/arret"));
    }
}
