package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.ReplenishmentStatus;
import com.bgroceries.mapping.entity.ReplenishmentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReplenishmentTaskRepository extends JpaRepository<ReplenishmentTask, String> {

    List<ReplenishmentTask> findAllByOrderByCreatedAtDesc();

    List<ReplenishmentTask> findByStatusOrderByCreatedAtDesc(ReplenishmentStatus status);

    List<ReplenishmentTask> findByAssignedToOrderByCreatedAtDesc(String assignedTo);

    List<ReplenishmentTask> findByShelfLocationIdOrderByCreatedAtDesc(String shelfLocationId);

    List<ReplenishmentTask> findByProductIdOrderByCreatedAtDesc(String productId);

    @Query("SELECT rt FROM ReplenishmentTask rt WHERE " +
           "(:status IS NULL OR rt.status = :status) AND " +
           "(:assignedTo IS NULL OR rt.assignedTo = :assignedTo) AND " +
           "(:productId IS NULL OR rt.product.id = :productId) AND " +
           "(:shelfLocId IS NULL OR rt.shelfLocation.id = :shelfLocId) " +
           "ORDER BY rt.createdAt DESC")
    List<ReplenishmentTask> findTasks(
            @Param("status") ReplenishmentStatus status,
            @Param("assignedTo") String assignedTo,
            @Param("productId") String productId,
            @Param("shelfLocId") String shelfLocId);
}
