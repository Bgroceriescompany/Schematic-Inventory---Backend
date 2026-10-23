package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.ProductGroup;
import com.bgroceries.mapping.repository.ProductGroupRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/product-groups", "/api/admin/product-groups"})
public class ProductGroupController {

    private final ProductGroupRepository productGroupRepository;

    public ProductGroupController(ProductGroupRepository productGroupRepository) {
        this.productGroupRepository = productGroupRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductGroup>>> getAll(
            @RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly,
            @RequestParam(value = "categoryCode", required = false) String categoryCode) {

        List<ProductGroup> list;
        if (categoryCode != null && !categoryCode.trim().isEmpty()) {
            list = productGroupRepository.findByCategoryCodeOrderByCodeAsc(categoryCode.trim());
        } else if (activeOnly) {
            list = productGroupRepository.findByActiveTrueOrderByCodeAsc();
        } else {
            list = productGroupRepository.findAllByOrderByCodeAsc();
        }
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductGroup>> getById(@PathVariable String id) {
        Optional<ProductGroup> found = productGroupRepository.findById(id);
        if (found.isEmpty()) {
            found = productGroupRepository.findByCode(id);
        }
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product group not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductGroup>> createProductGroup(@RequestBody ProductGroup pg) {
        try {
            if (pg.getId() == null || pg.getId().trim().isEmpty()) {
                pg.setId("pg-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (pg.getCode() == null || pg.getCode().trim().isEmpty()) {
                long count = productGroupRepository.count() + 1;
                pg.setCode(String.format("PG-%04d", count));
            }
            if (pg.getCreatedAt() == null) pg.setCreatedAt(LocalDateTime.now());
            pg.setUpdatedAt(LocalDateTime.now());

            ProductGroup saved = productGroupRepository.save(pg);
            return ResponseEntity.ok(ApiResponse.ok("Product group created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to create product group: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductGroup>> updateProductGroup(@PathVariable String id, @RequestBody ProductGroup pg) {
        Optional<ProductGroup> existing = productGroupRepository.findById(id);
        if (existing.isEmpty()) {
            existing = productGroupRepository.findByCode(id);
        }
        if (existing.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product group not found: " + id));
        }

        ProductGroup target = existing.get();
        if (pg.getCode() != null) target.setCode(pg.getCode());
        if (pg.getDescription() != null) target.setDescription(pg.getDescription());
        if (pg.getNameKh() != null) target.setNameKh(pg.getNameKh());
        if (pg.getCategoryCode() != null) target.setCategoryCode(pg.getCategoryCode());
        target.setActive(pg.isActive());
        target.setUpdatedAt(LocalDateTime.now());

        ProductGroup saved = productGroupRepository.save(target);
        return ResponseEntity.ok(ApiResponse.ok("Product group updated", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProductGroup(@PathVariable String id) {
        try {
            if (productGroupRepository.existsById(id)) {
                productGroupRepository.deleteById(id);
            } else {
                Optional<ProductGroup> byCode = productGroupRepository.findByCode(id);
                byCode.ifPresent(productGroupRepository::delete);
            }
            return ResponseEntity.ok(ApiResponse.ok("Product group deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete product group: " + e.getMessage()));
        }
    }
}
