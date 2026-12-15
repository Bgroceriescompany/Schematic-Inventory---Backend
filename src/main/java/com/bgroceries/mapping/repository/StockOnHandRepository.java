package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.StockOnHand;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockOnHandRepository extends JpaRepository<StockOnHand, String> {

    List<StockOnHand> findByProductId(String productId);

    List<StockOnHand> findByLocationId(String locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockOnHand s WHERE s.location.id = :locationId ORDER BY s.id")
    List<StockOnHand> findForUpdateByLocationId(@Param("locationId") String locationId);

    @Query("SELECT s FROM StockOnHand s WHERE s.location.id IN :locationIds AND s.qty > 0")
    List<StockOnHand> findActiveByLocationIds(@Param("locationIds") Collection<String> locationIds);

    @Query("SELECT s FROM StockOnHand s WHERE s.location.id IN :locationIds")
    List<StockOnHand> findByLocationIds(@Param("locationIds") Collection<String> locationIds);

    Page<StockOnHand> findByProductId(String productId, Pageable pageable);

    Page<StockOnHand> findByLocationId(String locationId, Pageable pageable);

    Page<StockOnHand> findByProductIdAndLocationId(String productId, String locationId, Pageable pageable);

    @Query("SELECT s FROM StockOnHand s WHERE s.product.id = :productId AND s.location.id = :locationId AND (s.batchNo = :batchNo OR (:batchNo IS NULL AND s.batchNo IS NULL))")
    Optional<StockOnHand> findByProductAndLocationAndBatch(
            @Param("productId") String productId,
            @Param("locationId") String locationId,
            @Param("batchNo") String batchNo
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockOnHand s WHERE s.product.id = :productId AND s.location.id = :locationId AND (s.batchNo = :batchNo OR (:batchNo IS NULL AND s.batchNo IS NULL))")
    Optional<StockOnHand> findForUpdateByProductAndLocationAndBatch(
            @Param("productId") String productId,
            @Param("locationId") String locationId,
            @Param("batchNo") String batchNo
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockOnHand s WHERE s.product.id = :productId AND s.location.id = :locationId ORDER BY s.expiryDate ASC, s.id ASC")
    List<StockOnHand> findForUpdateByProductAndLocation(@Param("productId") String productId, @Param("locationId") String locationId);

    @Query("SELECT s FROM StockOnHand s WHERE s.product.id = :productId AND s.location.id = :locationId")
    List<StockOnHand> findByProductAndLocation(@Param("productId") String productId, @Param("locationId") String locationId);

    @Query("SELECT s FROM StockOnHand s WHERE s.location.code = :locationCode")
    List<StockOnHand> findByLocationCode(@Param("locationCode") String locationCode);

    @Query("SELECT s FROM StockOnHand s WHERE s.product.sku = :sku")
    List<StockOnHand> findByProductSku(@Param("sku") String sku);

    @Query("SELECT COALESCE(SUM(s.qty), 0) FROM StockOnHand s WHERE s.product.id = :productId")
    Integer sumQtyByProductId(@Param("productId") String productId);

    @Query("SELECT COALESCE(SUM(s.qty), 0) FROM StockOnHand s WHERE s.product.id = :productId AND s.location.id = :locationId")
    Integer sumQtyByProductIdAndLocationId(@Param("productId") String productId, @Param("locationId") String locationId);

    /**
     * Single query grouped sum to completely eliminate N+1 loops in DashboardMetricsService.
     * Returns List of [productId, locationId, sumQty]
     */
    @Query("SELECT s.product.id, s.location.id, SUM(s.qty) FROM StockOnHand s WHERE (s.location.area = 'STORE' OR s.location.area IS NULL) GROUP BY s.product.id, s.location.id")
    List<Object[]> sumStoreQtyGroupedByProductAndLocation();
}
