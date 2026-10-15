package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.TransferStockRequest;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.RefillLog;
import com.bgroceries.mapping.entity.StockMovement;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.RefillLogRepository;
import com.bgroceries.mapping.service.StockMovementService;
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
    private final LocationCodeRepository locationCodeRepository;
    private final StockMovementService stockMovementService;

    public RefillController(RefillLogRepository refillLogRepository,
                            ProductRepository productRepository,
                            LocationCodeRepository locationCodeRepository,
                            StockMovementService stockMovementService) {
        this.refillLogRepository = refillLogRepository;
        this.productRepository = productRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.stockMovementService = stockMovementService;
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

    /**
     * Executes a replenishment action.
     * Moves stock from stock room to main store shelf via StockMovementService,
     * ensuring immutable ledger append, non-negative stock check, and linking movement_id.
     */
    @PostMapping({"", "/complete"})
    public ResponseEntity<ApiResponse<RefillLog>> createRefill(@RequestBody RefillLog log) {
        try {
            if (log.getId() == null || log.getId().trim().isEmpty()) {
                log.setId("REF-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
            }
            if (log.getCreatedAt() == null) {
                log.setCreatedAt(LocalDateTime.now());
            }

            // Find product
            Product product = null;
            if (log.getProductId() != null && !log.getProductId().trim().isEmpty()) {
                product = productRepository.findById(log.getProductId().trim()).orElse(null);
            }
            if (product == null && log.getProductSku() != null && !log.getProductSku().trim().isEmpty()) {
                product = productRepository.findBySku(log.getProductSku().trim()).orElse(null);
            }
            if (product == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Product not found for refill: " + log.getProductSku()));
            }

            // Resolve destination (Main Store shelf)
            String toLocStr = (log.getMainStoreLocationCode() != null && !log.getMainStoreLocationCode().trim().isEmpty())
                    ? log.getMainStoreLocationCode().trim()
                    : log.getLocationCode();
            LocationCode toLoc = findLocation(toLocStr);
            if (toLoc == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Store shelf location not found: " + toLocStr));
            }

            // Resolve source (Stock Room warehouse rack)
            String fromLocStr = (log.getStockRoomLocationCode() != null && !log.getStockRoomLocationCode().trim().isEmpty())
                    ? log.getStockRoomLocationCode().trim()
                    : product.getStockRoomLocationCode();
            LocationCode fromLoc = (fromLocStr != null && !fromLocStr.trim().isEmpty()) ? findLocation(fromLocStr) : null;

            int qty = log.getQuantity() != null ? log.getQuantity() : 0;
            if (qty <= 0) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Refill quantity must be greater than 0"));
            }

            // If a valid stock room location is linked, perform transactional REPLENISH movement
            if (fromLoc != null) {
                TransferStockRequest transferReq = new TransferStockRequest();
                transferReq.setProductId(product.getId());
                transferReq.setFromLocationId(fromLoc.getId());
                transferReq.setToLocationId(toLoc.getId());
                transferReq.setQty(qty);
                transferReq.setBatchNo(log.getBatchLot());
                transferReq.setType("REPLENISH");
                transferReq.setRefDoc(log.getId());
                transferReq.setReason("Shelf replenishment: " + (log.getNotes() != null ? log.getNotes() : "Standard refill"));
                transferReq.setUserId(log.getOperator());

                StockMovement movement = stockMovementService.transfer(transferReq);
                log.setMovementId(movement.getId());
            } else {
                // If no stock room was assigned yet, receive directly into the store shelf with ledger entry
                com.bgroceries.mapping.dto.ReceiveStockRequest recReq = new com.bgroceries.mapping.dto.ReceiveStockRequest();
                recReq.setProductId(product.getId());
                recReq.setLocationId(toLoc.getId());
                recReq.setQty(qty);
                recReq.setBatchNo(log.getBatchLot());
                recReq.setExpiryDate(log.getExpiryDate());
                recReq.setRefDoc(log.getId());
                recReq.setReason("Direct shelf stock / replenishment: " + (log.getNotes() != null ? log.getNotes() : "Refill"));
                recReq.setUserId(log.getOperator());

                StockMovement movement = stockMovementService.receive(recReq);
                log.setMovementId(movement.getId());
            }

            RefillLog saved = refillLogRepository.save(log);
            return ResponseEntity.ok(ApiResponse.ok("Refill completed successfully", saved));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to record refill: " + e.getMessage()));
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

    private LocationCode findLocation(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return null;
        String clean = identifier.trim();
        return locationCodeRepository.findById(clean)
                .or(() -> locationCodeRepository.findByCode(clean))
                .or(() -> locationCodeRepository.findByFullCode(clean))
                .orElse(null);
    }
}
