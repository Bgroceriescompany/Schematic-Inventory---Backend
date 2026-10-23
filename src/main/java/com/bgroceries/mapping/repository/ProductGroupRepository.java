package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.ProductGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductGroupRepository extends JpaRepository<ProductGroup, String> {

    Optional<ProductGroup> findByCode(String code);

    List<ProductGroup> findAllByOrderByCodeAsc();

    List<ProductGroup> findByActiveTrueOrderByCodeAsc();

    List<ProductGroup> findByCategoryCodeOrderByCodeAsc(String categoryCode);
}
