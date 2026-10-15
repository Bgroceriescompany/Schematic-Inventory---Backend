package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, String> {
    List<Zone> findByAreaOrderByNumberAsc(String area);
    List<Zone> findByArea(String area);
    Optional<Zone> findByCode(String code);
    Optional<Zone> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
}
