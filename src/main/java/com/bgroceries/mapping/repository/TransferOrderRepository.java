package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.TransferOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransferOrderRepository extends JpaRepository<TransferOrder, String> {
    Optional<TransferOrder> findByTransferNumber(String transferNumber);
    List<TransferOrder> findByStatus(String status);
    List<TransferOrder> findByTransferType(String transferType);
    List<TransferOrder> findByFromLocationId(String fromLocationId);
    List<TransferOrder> findByToLocationId(String toLocationId);
}
