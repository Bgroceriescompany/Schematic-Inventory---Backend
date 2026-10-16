package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.LocationCode;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/** Preserve the existing API and inventory services while routing writes by area. */
@Transactional
public class LocationCodeWriterImpl implements LocationCodeWriter {
    private final EntityManager entityManager;

    public LocationCodeWriterImpl(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override
    @SuppressWarnings("unchecked")
    public <S extends LocationCode> S save(S location) {
        LocationCode typed = LocationCode.forStorage(location);
        if (typed.getId() == null || typed.getId().isBlank()) {
            typed.setId("loc-" + java.util.UUID.randomUUID());
        }
        return (S) entityManager.merge(typed);
    }

    @Override
    public <S extends LocationCode> List<S> saveAll(Iterable<S> locations) {
        List<S> saved = new ArrayList<>();
        for (S location : locations) saved.add(save(location));
        return saved;
    }
}
