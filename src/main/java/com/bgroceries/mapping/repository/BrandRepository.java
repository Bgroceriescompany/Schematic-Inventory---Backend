package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, String> {

    Optional<Brand> findByCode(String code);

    List<Brand> findAllByOrderByCodeAsc();

    List<Brand> findByActiveTrueOrderByCodeAsc();
}
