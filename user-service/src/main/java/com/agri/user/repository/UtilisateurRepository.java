package com.agri.user.repository;

import com.agri.user.model.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<Utilisateur> findByActifTrueOrderByPrenomAsc();

    List<Utilisateur> findAllByOrderByRoleAscPrenomAsc();
}
