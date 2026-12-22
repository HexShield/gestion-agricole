package com.agri.gateway;

import java.net.ConnectException;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

/**
 * Un service qui vient de s'arreter reste quelques secondes dans Eureka : la connexion est refusee.
 * La passerelle repond alors 503 (indisponible) au lieu de 500 (erreur interne).
 */
@Component
@Order(-2) // avant la gestion d'erreurs de Spring Boot (-1), qui ecrit la reponse
public class ServiceArreteHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        Throwable cause = NestedExceptionUtils.getMostSpecificCause(ex);
        boolean arrete = ex instanceof ConnectException || cause instanceof ConnectException;
        return Mono.error(arrete ? new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, null, ex) : ex);
    }
}
