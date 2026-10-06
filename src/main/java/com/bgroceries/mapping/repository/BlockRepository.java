package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlockRepository extends JpaRepository<Block, String> {
    List<Block> findByFloorIdOrderByNumberAsc(String floorId);
    void deleteByFloorId(String floorId);
    boolean existsByProductId(String productId);
}
