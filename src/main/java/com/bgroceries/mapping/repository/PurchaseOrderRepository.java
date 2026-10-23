package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, String> {
    Optional<PurchaseOrder> findByPoNumber(String poNumber);
    List<PurchaseOrder> findByStatus(String status);
    List<PurchaseOrder> findBySupplierNameContainingIgnoreCase(String supplierName);

    @Query("SELECT p FROM PurchaseOrder p WHERE p.status IN :statuses ORDER BY p.orderDate DESC")
    List<PurchaseOrder> findByStatusIn(List<String> statuses);
}
