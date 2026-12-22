package com.agri.recolte.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Transmet le jeton JWT de l'utilisateur aux services appeles avec Feign. */
@Component
public class JetonFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requete) {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken auth) {
            requete.header("Authorization", "Bearer " + auth.getToken().getTokenValue());
        }
    }
}
