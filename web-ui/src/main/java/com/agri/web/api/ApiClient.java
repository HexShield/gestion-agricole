package com.agri.web.api;

import com.agri.web.security.Connecte;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Client HTTP de la passerelle : ajoute le jeton JWT et convertit les erreurs en ApiException. */
@Slf4j
@Component
public class ApiClient {

    private record Erreur(String message, Map<String, String> champs) {}

    private final RestClient client;

    public ApiClient(RestClient.Builder builder, @Value("${app.gateway-url}") String passerelle) {
        JdkClientHttpRequestFactory http = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        http.setReadTimeout(Duration.ofSeconds(20));
        this.client = builder.baseUrl(passerelle).requestFactory(http).build();
    }

    public <T> List<T> liste(String uri, Class<T[]> type) {
        T[] corps = appel(HttpMethod.GET, uri, null, type);
        return corps == null ? List.of() : List.of(corps);
    }

    public <T> T lire(String uri, Class<T> type) {
        return appel(HttpMethod.GET, uri, null, type);
    }

    public <T> T creer(String uri, Object corps, Class<T> type) {
        return appel(HttpMethod.POST, uri, corps, type);
    }

    /** POST si l'objet est nouveau (id null), PUT sinon. */
    public void enregistrer(String uri, Long id, Object corps) {
        if (id == null) {
            appel(HttpMethod.POST, uri, corps, Void.class);
        } else {
            modifier(uri + "/" + id, corps);
        }
    }

    public void modifier(String uri, Object corps) {
        appel(HttpMethod.PUT, uri, corps, Void.class);
    }

    public void supprimer(String uri, Long id) {
        appel(HttpMethod.DELETE, uri + "/" + id, null, Void.class);
    }

    private <T> T appel(HttpMethod methode, String uri, Object corps, Class<T> type) {
        try {
            RestClient.RequestBodySpec requete = client.method(methode).uri(uri);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Connecte moi) {
                requete.headers(h -> h.setBearerAuth(moi.token()));
            }
            if (corps != null) {
                requete.contentType(MediaType.APPLICATION_JSON).body(corps);
            }
            return type == Void.class ? vide(requete) : requete.retrieve().body(type);
        } catch (RestClientResponseException e) {
            throw erreur(e, uri);
        } catch (RestClientException e) {
            log.warn("Passerelle injoignable ({} {}) : {}", methode, uri, e.getMessage());
            throw new ApiException(503, "Service temporairement indisponible, réessayez dans un instant", null);
        }
    }

    private static <T> T vide(RestClient.RequestBodySpec requete) {
        requete.retrieve().toBodilessEntity();
        return null;
    }

    private static ApiException erreur(RestClientResponseException e, String uri) {
        int statut = e.getStatusCode().value();
        Erreur detail = null;
        try {
            detail = e.getResponseBodyAs(Erreur.class);
        } catch (RuntimeException illisible) {
            log.debug("Reponse d'erreur sans detail JSON");
        }
        // La passerelle repond elle aussi en JSON (sans "champs") : son message technique n'est pas affiche
        if (detail != null && detail.message() != null && detail.champs() != null) {
            return new ApiException(statut, detail.message(), detail.champs());
        }
        log.warn("Erreur {} sur {}", statut, uri);
        return new ApiException(statut, switch (statut) {
            case 401 -> "Votre session a expiré, reconnectez-vous";
            case 403 -> "Accès refusé : cette action est réservée aux gestionnaires.";
            case 404 -> "Élément introuvable";
            case 502, 503, 504 -> "Service temporairement indisponible, réessayez dans un instant";
            default -> "Une erreur est survenue (" + statut + ")";
        }, null);
    }
}
