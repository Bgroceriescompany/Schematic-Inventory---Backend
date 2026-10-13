package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.RefillLog;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.RefillLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/refill-history", "/api/refill", "/api/admin/refills"})
public class RefillController {

    private final RefillLogRepository refillLogRepository;
    private final ProductRepository productRepository;

    public RefillController(RefillLogRepository refillLogRepository, ProductRepository productRepository) {
        this.refillLogRepository = refillLogRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RefillLog>>> getAll(
            @RequestParam(value = "locationCode", required = false) String locationCode,
            @RequestParam(value = "sku", required = false) String sku,
            @RequestParam(value = "area", required = false) String area,
            @RequestParam(value = "query", required = false) String query) {

        if (query != null && !query.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.search(query.trim())));
        }
        if (locationCode != null && !locationCode.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.findByLocationCodeOrderByCreatedAtDesc(locationCode.trim())));
        }
        if (sku != null && !sku.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.findByProductSkuOrderByCreatedAtDesc(sku.trim())));
        }
        if (area != null && !area.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.findByAreaOrderByCreatedAtDesc(area.trim())));
        }

        return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.findAllByOrderByCreatedAtDesc()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RefillLog>> getById(@PathVariable String id) {
        Optional<RefillLog> found = refillLogRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Refill record not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @GetMapping("/by-location/{locationCode}")
    public ResponseEntity<ApiResponse<List<RefillLog>>> getByLocationCode(@PathVariable String locationCode) {
        return ResponseEntity.ok(ApiResponse.ok(refillLogRepository.findByLocationCodeOrderByCreatedAtDesc(locationCode)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RefillLog>> createRefill(@RequestBody RefillLog log) {
        try {
            if (log.getId() == null || log.getId().trim().isEmpty()) {
                log.setId("REF-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (log.getCreatedAt() == null) {
                log.setCreatedAt(LocalDateTime.now());
            }

            // If product exists in catalog, update stock quantity
            if (log.getProductSku() != null && !log.getProductSku().trim().isEmpty()) {
                Optional<Product> prodOpt = productRepository.findBySku(log.getProductSku().trim());
                if (prodOpt.isPresent()) {
                    Product prod = prodOpt.get();
                    int currentStock = prod.getStockQty() != null ? prod.getStockQty() : 0;
                    int addedQty = log.getQuantity() != null ? log.getQuantity() : 0;
                    prod.setStockQty(currentStock + addedQty);
                    productRepository.save(prod);
                    log.setPreviousStock(currentStock);
                    log.setNewStock(currentStock + addedQty);
                }
            } else if (log.getProductId() != null && !log.getProductId().trim().isEmpty()) {
                Optional<Product> prodOpt = productRepository.findById(log.getProductId().trim());
                if (prodOpt.isPresent()) {
                    Product prod = prodOpt.get();
                    int currentStock = prod.getStockQty() != null ? prod.getStockQty() : 0;
                    int addedQty = log.getQuantity() != null ? log.getQuantity() : 0;
                    prod.setStockQty(currentStock + addedQty);
                    productRepository.save(prod);
                    log.setPreviousStock(currentStock);
                    log.setNewStock(currentStock + addedQty);
                }
            }

            RefillLog saved = refillLogRepository.save(log);
            return ResponseEntity.ok(ApiResponse.ok("Refill logged successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to record refill: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<RefillLog>> updateVerification(
            @PathVariable String id,
            @RequestParam(value = "status", defaultValue = "VERIFIED") String status) {
        Optional<RefillLog> found = refillLogRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Refill record not found: " + id));
        }
        RefillLog log = found.get();
        log.setVerificationStatus(status);
        RefillLog updated = refillLogRepository.save(log);
        return ResponseEntity.ok(ApiResponse.ok("Verification status updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRefill(@PathVariable String id) {
        try {
            refillLogRepository.deleteById(id);
            return ResponseEntity.ok(ApiResponse.ok("Refill record deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete refill record: " + e.getMessage()));
        }
    }
}
