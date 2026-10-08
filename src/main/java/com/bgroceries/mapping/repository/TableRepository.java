package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<StoreTable, String> {
    List<StoreTable> findByZoneIdOrderByNumberAsc(String zoneId);
    List<StoreTable> findByZoneId(String zoneId);
    void deleteByZoneId(String zoneId);
}
