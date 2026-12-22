package com.agri.stock.repository;

import com.agri.stock.model.MouvementStock;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    List<MouvementStock> findTop20ByOrderByDateDesc();

    boolean existsByReference(String reference);
}
