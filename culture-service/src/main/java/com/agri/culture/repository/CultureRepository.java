package com.agri.culture.repository;

import com.agri.culture.model.Culture;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CultureRepository extends JpaRepository<Culture, Long> {
    List<Culture> findByParcelleId(Long parcelleId);
}
