package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Fixture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FixtureRepository extends JpaRepository<Fixture, String> {
    Optional<Fixture> findByFixtureCode(String fixtureCode);
    Optional<Fixture> findByFixtureCodeIgnoreCase(String fixtureCode);
    List<Fixture> findByAreaTypeOrderByFixtureCodeAsc(String areaType);
    List<Fixture> findByZoneId(String zoneId);
    List<Fixture> findByFixtureType(String fixtureType);
    boolean existsByFixtureCodeIgnoreCase(String fixtureCode);
}
