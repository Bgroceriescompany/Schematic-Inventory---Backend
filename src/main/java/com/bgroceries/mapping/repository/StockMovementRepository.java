package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, String> {

    Page<StockMovement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<StockMovement> findByRefDocAndType(String refDoc, String type);
    boolean existsByRefDocAndType(String refDoc, String type);
    List<StockMovement> findByRefDoc(String refDoc);

    Page<StockMovement> findByProductIdOrderByCreatedAtDesc(String productId, Pageable pageable);

    @Query("SELECT m FROM StockMovement m WHERE m.fromLocation.id = :locationId OR m.toLocation.id = :locationId ORDER BY m.createdAt DESC")
    Page<StockMovement> findByLocationId(@Param("locationId") String locationId, Pageable pageable);

    Page<StockMovement> findByTypeOrderByCreatedAtDesc(String type, Pageable pageable);

    @Query("SELECT m FROM StockMovement m WHERE (:productId IS NULL OR m.product.id = :productId) " +
           "AND (:locationId IS NULL OR m.fromLocation.id = :locationId OR m.toLocation.id = :locationId) " +
           "AND (:type IS NULL OR m.type = :type) ORDER BY m.createdAt DESC")
    Page<StockMovement> searchMovements(
            @Param("productId") String productId,
            @Param("locationId") String locationId,
            @Param("type") String type,
            Pageable pageable
    );
}
