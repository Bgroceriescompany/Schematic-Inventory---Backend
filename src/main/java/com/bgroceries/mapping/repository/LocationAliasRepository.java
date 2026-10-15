package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.LocationAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationAliasRepository extends JpaRepository<LocationAlias, String> {
    Optional<LocationAlias> findByAliasCodeIgnoreCase(String aliasCode);
    List<LocationAlias> findByLocationId(String locationId);
    List<LocationAlias> findByScheme(String scheme);
    boolean existsByAliasCodeIgnoreCase(String aliasCode);
    void deleteByLocationId(String locationId);
}
