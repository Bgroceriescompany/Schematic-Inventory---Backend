package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.Brand;
import com.bgroceries.mapping.repository.BrandRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/brands", "/api/admin/brands"})
public class BrandController {

    private final BrandRepository brandRepository;

    public BrandController(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Brand>>> getAll(@RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly) {
        List<Brand> list = activeOnly ? brandRepository.findByActiveTrueOrderByCodeAsc() : brandRepository.findAllByOrderByCodeAsc();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Brand>> getById(@PathVariable String id) {
        Optional<Brand> found = brandRepository.findById(id);
        if (found.isEmpty()) {
            found = brandRepository.findByCode(id);
        }
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Brand not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Brand>> createBrand(@RequestBody Brand brand) {
        try {
            if (brand.getId() == null || brand.getId().trim().isEmpty()) {
                brand.setId("brd-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (brand.getCode() == null || brand.getCode().trim().isEmpty()) {
                long count = brandRepository.count() + 1;
                brand.setCode(String.format("BR-%04d", count));
            }
            if (brand.getCreatedAt() == null) brand.setCreatedAt(LocalDateTime.now());
            brand.setUpdatedAt(LocalDateTime.now());

            Brand saved = brandRepository.save(brand);
            return ResponseEntity.ok(ApiResponse.ok("Brand created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to create brand: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Brand>> updateBrand(@PathVariable String id, @RequestBody Brand brand) {
        Optional<Brand> existing = brandRepository.findById(id);
        if (existing.isEmpty()) {
            existing = brandRepository.findByCode(id);
        }
        if (existing.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Brand not found: " + id));
        }

        Brand target = existing.get();
        if (brand.getCode() != null) target.setCode(brand.getCode());
        if (brand.getDescription() != null) target.setDescription(brand.getDescription());
        if (brand.getNameKh() != null) target.setNameKh(brand.getNameKh());
        target.setActive(brand.isActive());
        target.setUpdatedAt(LocalDateTime.now());

        Brand saved = brandRepository.save(target);
        return ResponseEntity.ok(ApiResponse.ok("Brand updated", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBrand(@PathVariable String id) {
        try {
            if (brandRepository.existsById(id)) {
                brandRepository.deleteById(id);
            } else {
                Optional<Brand> byCode = brandRepository.findByCode(id);
                byCode.ifPresent(brandRepository::delete);
            }
            return ResponseEntity.ok(ApiResponse.ok("Brand deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete brand: " + e.getMessage()));
        }
    }
}
