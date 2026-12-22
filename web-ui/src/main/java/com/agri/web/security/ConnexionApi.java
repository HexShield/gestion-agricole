package com.agri.web.security;

import com.agri.web.api.ApiClient;
import com.agri.web.api.ApiException;
import com.agri.web.model.Utilisateur;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

/** Connexion : user-service verifie le mot de passe et delivre le jeton JWT. */
@Component
@RequiredArgsConstructor
public class ConnexionApi implements AuthenticationProvider {

    private record Jeton(String token, Utilisateur utilisateur) {}

    private final ApiClient api;

    @Override
    public Authentication authenticate(Authentication demande) {
        Jeton jeton;
        try {
            jeton = api.creer("/api/auth/login", Map.of("username", demande.getName(),
                    "password", String.valueOf(demande.getCredentials())), Jeton.class);
        } catch (ApiException e) {
            if (e.getStatut() == 401) {
                throw new BadCredentialsException(e.getMessage());
            }
            throw new AuthenticationServiceException(e.getMessage(), e);
        }
        return UsernamePasswordAuthenticationToken.authenticated(new Connecte(jeton.utilisateur(), jeton.token()), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + jeton.utilisateur().getRole().name())));
    }

    @Override
    public boolean supports(Class<?> type) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(type);
    }
}
