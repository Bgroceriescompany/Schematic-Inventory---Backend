package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, String> {
    List<Zone> findByAreaOrderByNumberAsc(String area);
}
