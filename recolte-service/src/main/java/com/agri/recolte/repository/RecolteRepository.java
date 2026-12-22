package com.agri.recolte.repository;

import com.agri.recolte.model.Recolte;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface RecolteRepository extends JpaRepository<Recolte, Long> {

    List<Recolte> findAllByOrderByDateDescIdDesc();

    /** La reponse de stock-service peut arriver avant la fin de la transaction qui l'a demandee : on attend. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recolte r where r.id = :id")
    Optional<Recolte> verrouiller(Long id);
}
