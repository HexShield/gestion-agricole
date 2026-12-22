package com.agri.web.security;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

/**
 * Regles d'acces aux pages (chaque service verifie aussi le role contenu dans le jeton) :
 * <ul>
 *   <li>ADMIN : tout, y compris la gestion des utilisateurs ;</li>
 *   <li>GESTIONNAIRE : toutes les donnees agricoles ;</li>
 *   <li>OUVRIER : consultation, saisie des recoltes, cloture de ses propres travaux.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
                .requestMatchers("/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/recoltes/*/delete").hasAnyRole("ADMIN", "GESTIONNAIRE")
                .requestMatchers(HttpMethod.POST, "/recoltes", "/travaux/*/terminer", "/profil/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/**").hasAnyRole("ADMIN", "GESTIONNAIRE")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureHandler((request, response, ex) -> response.sendRedirect(request.getContextPath()
                        + (ex instanceof AuthenticationServiceException ? "/login?indisponible" : "/login?error")))
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            .exceptionHandling(ex -> ex.accessDeniedHandler(accesRefuse()));
        return http.build();
    }

    /** Action interdite : retour a la page precedente avec un message, au lieu d'une page 403. */
    private AccessDeniedHandler accesRefuse() {
        return (request, response, ex) -> {
            FlashMap flash = new FlashMap();
            flash.put("err", "Accès refusé : cette action est réservée aux gestionnaires.");
            new SessionFlashMapManager().saveOutputFlashMap(flash, request, response);
            response.sendRedirect(request.getContextPath() + pagePrecedente(request));
        };
    }

    private static String pagePrecedente(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getPath();
                if (path != null && path.startsWith("/") && !path.startsWith("/utilisateurs")) return path;
            } catch (IllegalArgumentException ignored) {
                // referer invalide
            }
        }
        return "/";
    }
}
