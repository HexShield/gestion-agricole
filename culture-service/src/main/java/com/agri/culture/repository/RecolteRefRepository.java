package com.agri.culture.repository;

import com.agri.culture.model.RecolteRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecolteRefRepository extends JpaRepository<RecolteRef, Long> {
    boolean existsByCultureIdAndAnnuleeFalse(Long cultureId);
}
