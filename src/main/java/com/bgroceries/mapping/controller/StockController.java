package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.StockMovement;
import com.bgroceries.mapping.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/stock", "/api/admin/stock"})
public class StockController {

    private final StockMovementService stockMovementService;

    public StockController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    /**
     * GET /api/stock?productId=...&locationId=...&page=0&size=20
     * Returns paginated StockOnHand records.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<StockOnHandDto>>> getStockOnHand(
            @RequestParam(value = "productId", required = false) String productId,
            @RequestParam(value = "locationId", required = false) String locationId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 200), Sort.by("updatedAt").descending());
        Page<StockOnHandDto> result = stockMovementService.getStockOnHand(productId, locationId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    /**
     * POST /api/stock/receive
     * Goods receipt into location.
     */
    @PostMapping("/receive")
    public ResponseEntity<ApiResponse<StockMovementDto>> receive(@Valid @RequestBody ReceiveStockRequest req) {
        try {
            StockMovement movement = stockMovementService.receive(req);
            return ResponseEntity.ok(ApiResponse.ok("Stock received successfully", StockMovementDto.fromEntity(movement)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/stock/putaway
     * Move goods from receiving/staging to storage slot.
     */
    @PostMapping("/putaway")
    public ResponseEntity<ApiResponse<StockMovementDto>> putAway(@Valid @RequestBody PutAwayStockRequest req) {
        try {
            StockMovement movement = stockMovementService.putAway(req);
            return ResponseEntity.ok(ApiResponse.ok("Stock put away successfully", StockMovementDto.fromEntity(movement)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/stock/transfer
     * Move stock between locations (or replenish shelf).
     */
    @PostMapping("/transfer/batch")
    public ResponseEntity<ApiResponse<java.util.List<StockMovementDto>>> transferBatch(
            @RequestBody java.util.List<TransferStockRequest> requests) {
        try {
            var result = stockMovementService.transferBatch(requests).stream().map(StockMovementDto::fromEntity).toList();
            return ResponseEntity.ok(ApiResponse.ok("All products transferred successfully", result));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<StockMovementDto>> transfer(@Valid @RequestBody TransferStockRequest req) {
        try {
            StockMovement movement = stockMovementService.transfer(req);
            return ResponseEntity.ok(ApiResponse.ok("Stock transferred successfully", StockMovementDto.fromEntity(movement)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/stock/adjust
     * Reconcile inventory difference from cycle count or audit.
     */
    @PostMapping("/adjust")
    public ResponseEntity<ApiResponse<StockMovementDto>> adjust(@Valid @RequestBody AdjustStockRequest req) {
        try {
            StockMovement movement = stockMovementService.adjust(req);
            StockMovementDto dto = movement != null ? StockMovementDto.fromEntity(movement) : null;
            return ResponseEntity.ok(ApiResponse.ok("Stock adjusted successfully", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/stock/damage
     * Write-off damaged or expired stock.
     */
    @PostMapping("/damage")
    public ResponseEntity<ApiResponse<StockMovementDto>> damage(@Valid @RequestBody DamageStockRequest req) {
        try {
            StockMovement movement = stockMovementService.damage(req);
            return ResponseEntity.ok(ApiResponse.ok("Damaged stock written off", StockMovementDto.fromEntity(movement)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/deduct/batch")
    public ResponseEntity<ApiResponse<java.util.List<StockMovementDto>>> deductBatch(
            @RequestBody java.util.List<DamageStockRequest> requests,
            @RequestParam(defaultValue = "false") boolean writeOff) {
        try {
            var result = stockMovementService.deductBatch(requests, writeOff).stream().map(StockMovementDto::fromEntity).toList();
            return ResponseEntity.ok(ApiResponse.ok("All products deducted successfully", result));
        } catch (IllegalArgumentException | IllegalStateException error) {
            return ResponseEntity.badRequest().body(ApiResponse.error(error.getMessage()));
        }
    }

    @PostMapping("/deduct")
    public ResponseEntity<ApiResponse<StockMovementDto>> deduct(@Valid @RequestBody DamageStockRequest req) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Stock deducted successfully", StockMovementDto.fromEntity(stockMovementService.deduct(req))));
        } catch (IllegalArgumentException | IllegalStateException error) {
            return ResponseEntity.badRequest().body(ApiResponse.error(error.getMessage()));
        }
    }

    /**
     * GET /api/stock/movements?productId=...&locationId=...&type=...&page=0&size=20
     * Immutable stock movements ledger.
     */
    @GetMapping("/movements")
    public ResponseEntity<ApiResponse<Page<StockMovementDto>>> getMovements(
            @RequestParam(value = "productId", required = false) String productId,
            @RequestParam(value = "locationId", required = false) String locationId,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 200));
        Page<StockMovementDto> result = stockMovementService.getMovements(productId, locationId, type, pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
