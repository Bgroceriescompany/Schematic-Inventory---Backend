package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, String> {

    Optional<UnitOfMeasure> findByCode(String code);

    List<UnitOfMeasure> findAllByOrderByCodeAsc();

    List<UnitOfMeasure> findByActiveTrueOrderByCodeAsc();
}
