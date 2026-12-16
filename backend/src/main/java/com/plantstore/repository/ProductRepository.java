package com.plantstore.repository;

import com.plantstore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long> {

    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(
            String sku, Long id);

    List<Product> findAllByOrderByNameAsc();

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByStockQuantityLessThanEqual(
            Integer quantity);

    List<Product> findByActiveTrue();
}