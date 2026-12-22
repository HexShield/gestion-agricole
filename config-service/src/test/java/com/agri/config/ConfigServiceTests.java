package com.agri.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Chaque service recoit sa configuration propre et la configuration commune. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
class ConfigServiceTests {

    @LocalServerPort int port;

    @Test
    void laConfigurationDeStockServiceEstServie() throws Exception {
        String corps = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/stock-service/default")).build(),
                HttpResponse.BodyHandlers.ofString()).body();
        assertTrue(corps.contains("db_stock"), corps);
        assertTrue(corps.contains("app.jwt.secret"), corps);
    }
}
