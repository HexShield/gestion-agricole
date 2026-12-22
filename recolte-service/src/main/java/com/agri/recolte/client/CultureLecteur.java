package com.agri.recolte.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Lecture d'une culture protegee par une nouvelle tentative et un disjoncteur (Resilience4j). */
@Component
@RequiredArgsConstructor
public class CultureLecteur {

    private final CultureClient client;

    @CircuitBreaker(name = "culture")
    @Retry(name = "culture", fallbackMethod = "echec")
    public CultureDTO lire(Long id) {
        return client.getCulture(id);
    }

    @SuppressWarnings("unused") // appelee par Resilience4j
    private CultureDTO echec(Long id, Throwable t) {
        if (t instanceof FeignException.NotFound) {
            throw new NoSuchElementException("Culture introuvable");
        }
        throw new ServiceIndisponibleException("Service des cultures temporairement indisponible", t);
    }
}
