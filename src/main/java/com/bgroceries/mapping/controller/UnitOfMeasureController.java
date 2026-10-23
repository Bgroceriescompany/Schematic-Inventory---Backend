package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.UnitOfMeasure;
import com.bgroceries.mapping.repository.UnitOfMeasureRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/unit-of-measures", "/api/admin/unit-of-measures"})
public class UnitOfMeasureController {

    private final UnitOfMeasureRepository unitOfMeasureRepository;

    public UnitOfMeasureController(UnitOfMeasureRepository unitOfMeasureRepository) {
        this.unitOfMeasureRepository = unitOfMeasureRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UnitOfMeasure>>> getAll(@RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly) {
        List<UnitOfMeasure> list = activeOnly ? unitOfMeasureRepository.findByActiveTrueOrderByCodeAsc() : unitOfMeasureRepository.findAllByOrderByCodeAsc();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UnitOfMeasure>> getById(@PathVariable String id) {
        Optional<UnitOfMeasure> found = unitOfMeasureRepository.findById(id);
        if (found.isEmpty()) {
            found = unitOfMeasureRepository.findByCode(id);
        }
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Unit of measure not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UnitOfMeasure>> createUnit(@RequestBody UnitOfMeasure uom) {
        try {
            if (uom.getId() == null || uom.getId().trim().isEmpty()) {
                uom.setId("uom-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (uom.getCode() == null || uom.getCode().trim().isEmpty()) {
                long count = unitOfMeasureRepository.count() + 1;
                uom.setCode(String.format("UOM-%04d", count));
            }
            if (uom.getCreatedAt() == null) uom.setCreatedAt(LocalDateTime.now());
            uom.setUpdatedAt(LocalDateTime.now());

            UnitOfMeasure saved = unitOfMeasureRepository.save(uom);
            return ResponseEntity.ok(ApiResponse.ok("Unit of measure created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to create unit of measure: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UnitOfMeasure>> updateUnit(@PathVariable String id, @RequestBody UnitOfMeasure uom) {
        Optional<UnitOfMeasure> existing = unitOfMeasureRepository.findById(id);
        if (existing.isEmpty()) {
            existing = unitOfMeasureRepository.findByCode(id);
        }
        if (existing.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Unit of measure not found: " + id));
        }

        UnitOfMeasure target = existing.get();
        if (uom.getCode() != null) target.setCode(uom.getCode());
        if (uom.getDescription() != null) target.setDescription(uom.getDescription());
        if (uom.getNameKh() != null) target.setNameKh(uom.getNameKh());
        target.setActive(uom.isActive());
        target.setUpdatedAt(LocalDateTime.now());

        UnitOfMeasure saved = unitOfMeasureRepository.save(target);
        return ResponseEntity.ok(ApiResponse.ok("Unit of measure updated", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUnit(@PathVariable String id) {
        try {
            if (unitOfMeasureRepository.existsById(id)) {
                unitOfMeasureRepository.deleteById(id);
            } else {
                Optional<UnitOfMeasure> byCode = unitOfMeasureRepository.findByCode(id);
                byCode.ifPresent(unitOfMeasureRepository::delete);
            }
            return ResponseEntity.ok(ApiResponse.ok("Unit of measure deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete unit of measure: " + e.getMessage()));
        }
    }
}
