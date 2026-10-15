package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.Category;
import com.bgroceries.mapping.repository.CategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/categories", "/api/admin/categories"})
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getAll(
            @RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "categoryType", required = false) String categoryType) {
        
        String effectiveType = (type != null && !type.trim().isEmpty()) ? type.trim() : categoryType;
        List<Category> list;
        if (effectiveType != null && !effectiveType.trim().isEmpty() && !effectiveType.equalsIgnoreCase("ALL")) {
            list = activeOnly
                ? categoryRepository.findByCategoryTypeIgnoreCaseAndActiveTrueOrderByCodeAsc(effectiveType)
                : categoryRepository.findByCategoryTypeIgnoreCaseOrderByCodeAsc(effectiveType);
        } else {
            list = activeOnly
                ? categoryRepository.findByActiveTrueOrderByCodeAsc()
                : categoryRepository.findAllByOrderByCodeAsc();
        }
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> getById(@PathVariable String id) {
        Optional<Category> found = categoryRepository.findById(id);
        if (found.isEmpty()) {
            found = categoryRepository.findByCode(id);
        }
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Category not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Category>> createCategory(@RequestBody Category cat) {
        try {
            if (cat.getId() == null || cat.getId().trim().isEmpty()) {
                cat.setId("cat-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (cat.getCode() == null || cat.getCode().trim().isEmpty()) {
                long count = categoryRepository.count() + 1;
                cat.setCode(String.format("CT-%04d", count));
            }
            if (cat.getCategoryType() == null || cat.getCategoryType().trim().isEmpty()) {
                cat.setCategoryType("PRODUCT");
            } else {
                cat.setCategoryType(cat.getCategoryType().toUpperCase().trim());
            }
            if (cat.getCreatedAt() == null) cat.setCreatedAt(LocalDateTime.now());
            cat.setUpdatedAt(LocalDateTime.now());

            Category saved = categoryRepository.save(cat);
            return ResponseEntity.ok(ApiResponse.ok("Category created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to create category: " + e.getMessage()));
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<Category>>> bulkUpsert(@RequestBody List<Category> categories) {
        try {
            List<Category> result = new ArrayList<>();
            long count = categoryRepository.count();

            for (Category cat : categories) {
                if (cat == null || ((cat.getDescription() == null || cat.getDescription().trim().isEmpty()) &&
                                    (cat.getCode() == null || cat.getCode().trim().isEmpty()))) {
                    continue;
                }

                Optional<Category> existing = Optional.empty();
                if (cat.getId() != null && !cat.getId().trim().isEmpty()) {
                    existing = categoryRepository.findById(cat.getId());
                }
                if (existing.isEmpty() && cat.getCode() != null && !cat.getCode().trim().isEmpty()) {
                    existing = categoryRepository.findByCode(cat.getCode());
                }

                Category target = existing.orElse(cat);
                if (existing.isEmpty()) {
                    if (target.getId() == null || target.getId().trim().isEmpty()) {
                        target.setId("cat-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
                    }
                    if (target.getCode() == null || target.getCode().trim().isEmpty()) {
                        count++;
                        target.setCode(String.format("CT-%04d", count));
                    }
                    if (target.getCreatedAt() == null) target.setCreatedAt(LocalDateTime.now());
                } else {
                    if (cat.getDescription() != null) target.setDescription(cat.getDescription());
                    if (cat.getNameKh() != null) target.setNameKh(cat.getNameKh());
                }

                if (cat.getCategoryType() != null && !cat.getCategoryType().trim().isEmpty()) {
                    target.setCategoryType(cat.getCategoryType().toUpperCase().trim());
                } else if (target.getCategoryType() == null || target.getCategoryType().trim().isEmpty()) {
                    target.setCategoryType("PRODUCT");
                }

                target.setActive(cat.isActive());
                target.setUpdatedAt(LocalDateTime.now());
                result.add(categoryRepository.save(target));
            }

            return ResponseEntity.ok(ApiResponse.ok("Categories saved", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to bulk save categories: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> updateCategory(@PathVariable String id, @RequestBody Category cat) {
        Optional<Category> existing = categoryRepository.findById(id);
        if (existing.isEmpty()) {
            existing = categoryRepository.findByCode(id);
        }
        if (existing.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Category not found: " + id));
        }

        Category target = existing.get();
        if (cat.getCode() != null) target.setCode(cat.getCode());
        if (cat.getDescription() != null) target.setDescription(cat.getDescription());
        if (cat.getNameKh() != null) target.setNameKh(cat.getNameKh());
        if (cat.getCategoryType() != null && !cat.getCategoryType().trim().isEmpty()) {
            target.setCategoryType(cat.getCategoryType().toUpperCase().trim());
        }
        target.setActive(cat.isActive());
        target.setUpdatedAt(LocalDateTime.now());

        Category saved = categoryRepository.save(target);
        return ResponseEntity.ok(ApiResponse.ok("Category updated", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable String id) {
        try {
            if (categoryRepository.existsById(id)) {
                categoryRepository.deleteById(id);
            } else {
                Optional<Category> byCode = categoryRepository.findByCode(id);
                byCode.ifPresent(categoryRepository::delete);
            }
            return ResponseEntity.ok(ApiResponse.ok("Category deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete category: " + e.getMessage()));
        }
    }
}
