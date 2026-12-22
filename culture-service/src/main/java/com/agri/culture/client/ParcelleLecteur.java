package com.agri.culture.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Lecture d'une parcelle protegee par une nouvelle tentative et un disjoncteur (Resilience4j). */
@Component
@RequiredArgsConstructor
public class ParcelleLecteur {

    private final ParcelleClient client;

    @CircuitBreaker(name = "exploitation")
    @Retry(name = "exploitation", fallbackMethod = "echec")
    public ParcelleDTO lire(Long id) {
        return client.getParcelle(id);
    }

    @SuppressWarnings("unused") // appelee par Resilience4j
    private ParcelleDTO echec(Long id, Throwable t) {
        if (t instanceof FeignException.NotFound) {
            throw new NoSuchElementException("Parcelle introuvable");
        }
        throw new ServiceIndisponibleException("Service des exploitations temporairement indisponible", t);
    }
}
