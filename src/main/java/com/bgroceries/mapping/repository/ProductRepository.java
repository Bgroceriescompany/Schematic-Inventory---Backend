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
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findForUpdateById(@Param("id") String id);
    Optional<Product> findBySku(String sku);
    Optional<Product> findByBarcode(String barcode);
    boolean existsBySku(String sku);
    boolean existsByBarcodeIgnoreCase(String barcode);
    boolean existsBySkuAndIdNot(String sku, String id);
    List<Product> findByCategory(String category);
    List<Product> findByMainStoreLocationCode(String mainStoreLocationCode);
    List<Product> findByStockRoomLocationCode(String stockRoomLocationCode);

    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.nameEn) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.nameKm) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "(:q IS NOT NULL AND p.barcode IS NOT NULL AND LOWER(p.barcode) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(:q IS NOT NULL AND p.categoryDesc IS NOT NULL AND LOWER(p.categoryDesc) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(:q IS NOT NULL AND p.mainStoreLocationCode IS NOT NULL AND LOWER(p.mainStoreLocationCode) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(:q IS NOT NULL AND p.stockRoomLocationCode IS NOT NULL AND LOWER(p.stockRoomLocationCode) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Product> searchProducts(@Param("q") String query);
}
