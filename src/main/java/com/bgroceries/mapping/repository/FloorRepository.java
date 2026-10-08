package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FloorRepository extends JpaRepository<Floor, String> {
    List<Floor> findByTableIdOrderByNumberAsc(String tableId);
    List<Floor> findByTableId(String tableId);
    void deleteByTableId(String tableId);
}
