package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.SlotMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SlotMappingRepository extends JpaRepository<SlotMapping, String> {
    boolean existsByStoreBlockId(String storeBlockId);
    boolean existsByStockBlockId(String stockBlockId);
    boolean existsByProductId(String productId);
    List<SlotMapping> findByProductId(String productId);
    void deleteByProductId(String productId);
    Optional<SlotMapping> findByStoreBlockId(String storeBlockId);
    Optional<SlotMapping> findByStockBlockId(String stockBlockId);
}
