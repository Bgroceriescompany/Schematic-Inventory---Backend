package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.service.ReceivingPutAwayService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/receiving", "/api/admin/receiving"})
public class ReceivingController {

    private final ReceivingPutAwayService receivingPutAwayService;

    public ReceivingController(ReceivingPutAwayService receivingPutAwayService) {
        this.receivingPutAwayService = receivingPutAwayService;
    }

    /**
     * POST /api/receiving/staging
     * Scan product, quantity, batch, expiry -> RECEIVE into staging location.
     */
    @PostMapping("/staging")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<StockMovementDto>> receiveIntoStaging(@RequestBody ReceiveStagingRequest req) {
        try {
            StockMovementDto dto = receivingPutAwayService.receiveIntoStaging(req);
            return ResponseEntity.ok(ApiResponse.ok("Stock received into staging successfully", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET /api/receiving/staging
     * View all products currently in staging area awaiting put-away.
     */
    @GetMapping("/staging")
    public ResponseEntity<ApiResponse<List<StockOnHandDto>>> getStagingInventory() {
        return ResponseEntity.ok(ApiResponse.ok(receivingPutAwayService.getStagingInventory()));
    }

    @PostMapping("/staging/batch")
    public ResponseEntity<ApiResponse<List<StockMovementDto>>> receiveBatch(@RequestBody List<ReceiveStagingRequest> requests) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(receivingPutAwayService.receiveBatchIntoStaging(requests)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET /api/receiving/put-away-suggestions?productId=...&batchNo=...
     */
    @GetMapping("/put-away-suggestions")
    public ResponseEntity<ApiResponse<PutAwaySuggestionDto>> getPutAwaySuggestions(
            @RequestParam("productId") String productId,
            @RequestParam(value = "batchNo", required = false) String batchNo) {
        try {
            PutAwaySuggestionDto dto = receivingPutAwayService.getPutAwaySuggestions(productId, batchNo);
            return ResponseEntity.ok(ApiResponse.ok(dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/receiving/confirm-put-away
     */
    @PostMapping("/confirm-put-away")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<StockMovementDto>> confirmPutAway(@Valid @RequestBody PutAwayStockRequest req) {
        try {
            StockMovementDto dto = receivingPutAwayService.confirmPutAway(req);
            return ResponseEntity.ok(ApiResponse.ok("Stock successfully put away into location", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
