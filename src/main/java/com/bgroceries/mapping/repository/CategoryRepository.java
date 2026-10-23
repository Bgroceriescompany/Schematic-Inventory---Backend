package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {

    Optional<Category> findByCode(String code);

    List<Category> findAllByOrderByCodeAsc();

    List<Category> findByActiveTrueOrderByCodeAsc();

    List<Category> findByCategoryTypeIgnoreCaseOrderByCodeAsc(String categoryType);

    List<Category> findByCategoryTypeIgnoreCaseAndActiveTrueOrderByCodeAsc(String categoryType);
}
