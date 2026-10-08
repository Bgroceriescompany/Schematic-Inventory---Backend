package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    Optional<Product> findBySku(String sku);
    Optional<Product> findByBarcode(String barcode);
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, String id);
    List<Product> findByCategory(String category);

    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.nameEn) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.nameKm) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "(:q IS NOT NULL AND p.barcode IS NOT NULL AND LOWER(p.barcode) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(:q IS NOT NULL AND p.categoryDesc IS NOT NULL AND LOWER(p.categoryDesc) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Product> searchProducts(@Param("q") String query);
}
