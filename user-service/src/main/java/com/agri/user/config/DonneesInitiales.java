package com.agri.user.config;

import com.agri.user.model.Utilisateur;
import com.agri.user.model.Utilisateur.Role;
import com.agri.user.repository.UtilisateurRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Base vide : cree les comptes de demonstration, ou seulement admin si app.demo-data=false. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DonneesInitiales implements ApplicationRunner {

    private static final String MDP_DEMO = "agri2026";

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;

    @Value("${app.demo-data:false}")
    private boolean demo;

    @Override
    public void run(ApplicationArguments args) {
        if (repo.count() > 0) {
            return;
        }
        if (!demo) {
            Utilisateur admin = new Utilisateur("Admin", "Système", "admin", Role.ADMIN, null);
            admin.setPassword(encoder.encode("admin123"));
            repo.save(admin);
            log.warn("Compte initial cree : admin / admin123 - changez ce mot de passe !");
            return;
        }
        List<Utilisateur> comptes = List.of(
            new Utilisateur("Anas", "Hasnassi", "anas", Role.ADMIN, "06 61 23 45 67"),
            new Utilisateur("Youssef", "El Amrani", "youssef", Role.GESTIONNAIRE, "06 62 34 56 78"),
            new Utilisateur("Fatima Zahra", "Bennani", "fatima", Role.GESTIONNAIRE, "06 63 45 67 89"),
            new Utilisateur("Hamid", "Ouazzani", "hamid", Role.OUVRIER, "06 64 56 78 90"),
            new Utilisateur("Khadija", "Alaoui", "khadija", Role.OUVRIER, "06 65 67 89 01"),
            new Utilisateur("Saïd", "Berrada", "said", Role.OUVRIER, "06 66 78 90 12"));
        String hash = encoder.encode(MDP_DEMO);
        comptes.forEach(c -> c.setPassword(hash));
        repo.saveAll(comptes);
        log.info("{} comptes de demonstration crees (mot de passe : {})", comptes.size(), MDP_DEMO);
    }
}
