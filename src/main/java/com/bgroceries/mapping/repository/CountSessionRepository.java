package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.CountSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountSessionRepository extends JpaRepository<CountSession, String> {
    Optional<CountSession> findBySessionNo(String sessionNo);
    List<CountSession> findByStatus(String status);
    List<CountSession> findByZoneCode(String zoneCode);
    List<CountSession> findAllByOrderByCreatedAtDesc();
}
