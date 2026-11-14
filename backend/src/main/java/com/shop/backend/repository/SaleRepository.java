
package com.shop.backend.repository;

import com.shop.backend.model.Sale;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Override
    @EntityGraph(attributePaths = {
            "employee",
            "saleItems",
            "saleItems.product"
    })
    List<Sale> findAll();

    @Override
    @EntityGraph(attributePaths = {
            "employee",
            "saleItems",
            "saleItems.product"
    })
    Optional<Sale> findById(Long id);
}
