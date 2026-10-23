package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.RefillLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefillLogRepository extends JpaRepository<RefillLog, String> {

    List<RefillLog> findAllByOrderByCreatedAtDesc();

    List<RefillLog> findByLocationCodeOrderByCreatedAtDesc(String locationCode);

    List<RefillLog> findByProductSkuOrderByCreatedAtDesc(String productSku);

    List<RefillLog> findByAreaOrderByCreatedAtDesc(String area);

    @Query("SELECT r FROM RefillLog r WHERE " +
           "LOWER(r.locationCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(r.productSku) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(r.productName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(r.operator) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(r.batchLot) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(r.notes) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "ORDER BY r.createdAt DESC")
    List<RefillLog> search(@Param("kw") String kw);
}
