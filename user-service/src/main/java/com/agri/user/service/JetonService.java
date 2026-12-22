package com.agri.user.service;

import com.agri.user.model.Utilisateur;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

/** Emission des jetons JWT : identifiant (sub) et role, signes avec la cle partagee. */
@Service
public class JetonService {

    private final JwtEncoder encoder;
    private final Duration duree;

    public JetonService(SecretKey cleJwt, @Value("${app.jwt.duree:8h}") Duration duree) {
        this.encoder = NimbusJwtEncoder.withSecretKey(cleJwt).build();
        this.duree = duree;
    }

    public String creer(Utilisateur u) {
        Instant maintenant = Instant.now();
        JwtClaimsSet contenu = JwtClaimsSet.builder()
                .issuer("user-service")
                .subject(u.getUsername())
                .claim("role", u.getRole().name())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(duree))
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), contenu)).getTokenValue();
    }
}
