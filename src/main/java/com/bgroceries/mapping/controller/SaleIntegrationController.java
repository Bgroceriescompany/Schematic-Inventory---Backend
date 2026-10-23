package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.service.StockSaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/stock/sale", "/api/integration/sale"})
public class SaleIntegrationController {

    private final StockSaleService stockSaleService;

    public SaleIntegrationController(StockSaleService stockSaleService) {
        this.stockSaleService = stockSaleService;
    }

    /**
     * POST /api/stock/sale
     * Idempotent by ref_doc.
     * Deducts stock from shelf locations using oldest-expiry-first (FEFO)
     * and generates a pick list ordered by walking path sequence.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SaleOrderResponse>> processSale(@RequestBody SaleStockRequest req) {
        try {
            SaleOrderResponse response = stockSaleService.processSale(req);
            return ResponseEntity.ok(ApiResponse.ok("Sale processed successfully", response));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
