package com.agri.stock.repository;

import com.agri.stock.model.Stock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    /** Verrouille la ligne : une vente et une recolte simultanees ne s'ecrasent pas. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findByProduitIgnoreCase(String produit);
}
