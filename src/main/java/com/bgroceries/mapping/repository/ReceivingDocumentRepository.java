package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.ReceivingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceivingDocumentRepository extends JpaRepository<ReceivingDocument, String> {
    Optional<ReceivingDocument> findByGrnNumber(String grnNumber);
    List<ReceivingDocument> findByStatus(String status);
    List<ReceivingDocument> findByPoNumber(String poNumber);
    List<ReceivingDocument> findBySupplierNameContainingIgnoreCase(String supplierName);
}
