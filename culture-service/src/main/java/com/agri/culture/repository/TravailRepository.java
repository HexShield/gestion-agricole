package com.agri.culture.repository;

import com.agri.culture.model.Travail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravailRepository extends JpaRepository<Travail, Long> {
    boolean existsByCultureId(Long cultureId);
}
