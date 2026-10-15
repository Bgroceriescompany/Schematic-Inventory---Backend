package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.PlanogramAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface PlanogramAssignmentRepository extends JpaRepository<PlanogramAssignment, String> {

    List<PlanogramAssignment> findByLocationId(String locationId);

    List<PlanogramAssignment> findByProductId(String productId);

    List<PlanogramAssignment> findByLocationIdAndProductId(String locationId, String productId);

    @Query("SELECT pa FROM PlanogramAssignment pa WHERE pa.location.id = :locationId " +
           "AND (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now)")
    List<PlanogramAssignment> findActiveByLocation(@Param("locationId") String locationId, @Param("now") LocalDateTime now);

    @Query("SELECT pa FROM PlanogramAssignment pa JOIN FETCH pa.product WHERE pa.location.id IN :locationIds " +
           "AND (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now)")
    List<PlanogramAssignment> findActiveByLocationIdsWithProduct(
            @Param("locationIds") Collection<String> locationIds,
            @Param("now") LocalDateTime now
    );

    @Query("SELECT pa FROM PlanogramAssignment pa WHERE pa.product.id = :productId " +
           "AND (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now)")
    List<PlanogramAssignment> findActiveByProduct(@Param("productId") String productId, @Param("now") LocalDateTime now);

    @Query("SELECT pa FROM PlanogramAssignment pa WHERE pa.location.area = 'STORE' " +
           "AND (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now)")
    List<PlanogramAssignment> findAllActiveStoreAssignments(@Param("now") LocalDateTime now);

    @Query("SELECT pa FROM PlanogramAssignment pa WHERE pa.location.id = :locationId " +
           "AND pa.product.id = :productId " +
           "AND (:excludeId IS NULL OR pa.id <> :excludeId) " +
           "AND (:validTo IS NULL OR pa.validFrom < :validTo) " +
           "AND (pa.validTo IS NULL OR :validFrom < pa.validTo)")
    List<PlanogramAssignment> findOverlapping(
            @Param("locationId") String locationId,
            @Param("productId") String productId,
            @Param("validFrom") LocalDateTime validFrom,
            @Param("validTo") LocalDateTime validTo,
            @Param("excludeId") String excludeId);

    @Query("SELECT p.id FROM Product p WHERE p.id NOT IN (" +
           "SELECT DISTINCT pa.product.id FROM PlanogramAssignment pa " +
           "WHERE pa.location.area = 'STORE' " +
           "AND (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now))")
    List<String> findProductIdsWithoutStoreAssignment(@Param("now") LocalDateTime now);

    @Query("SELECT l.id FROM LocationCode l WHERE l.area = 'STORE' AND l.status = 'ACTIVE' AND l.id NOT IN (" +
           "SELECT DISTINCT pa.location.id FROM PlanogramAssignment pa " +
           "WHERE (pa.validFrom IS NULL OR pa.validFrom <= :now) " +
           "AND (pa.validTo IS NULL OR pa.validTo > :now))")
    List<String> findStoreLocationIdsWithoutAssignment(@Param("now") LocalDateTime now);
}
