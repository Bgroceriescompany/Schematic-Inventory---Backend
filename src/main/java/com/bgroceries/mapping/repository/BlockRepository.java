package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockRepository extends JpaRepository<Block, String> {
    List<Block> findByFloorIdOrderByNumberAsc(String floorId);
    void deleteByFloorId(String floorId);
    boolean existsByProductId(String productId);

    Optional<Block> findByCode(String code);
    Optional<Block> findByLocationCode(String locationCode);
    List<Block> findByProductId(String productId);

    @Query("SELECT b FROM Block b WHERE " +
           "LOWER(b.code) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "(b.locationCode IS NOT NULL AND LOWER(b.locationCode) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(b.cell IS NOT NULL AND LOWER(b.cell) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(b.position IS NOT NULL AND LOWER(b.position) LIKE LOWER(CONCAT('%', :q, '%'))) OR " +
           "(b.categoryDesc IS NOT NULL AND LOWER(b.categoryDesc) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Block> searchBlocks(@Param("q") String query);
}
