package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.service.ProductStockImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/products", "/api/admin/products"})
public class ProductStockImportController {
    private final ProductStockImportService service;
    public ProductStockImportController(ProductStockImportService service) { this.service = service; }

    @PostMapping("/import-stock")
    public ResponseEntity<ApiResponse<Product>> importStock(@RequestBody ProductStockImportService.ImportRow row) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.importRow(row)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/safe-import/confirm")
    public ResponseEntity<ApiResponse<Integer>> confirmNewProducts(@RequestBody java.util.List<ProductStockImportService.ImportRow> rows) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.confirmNewProducts(rows)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/import-stock/main-store/{code}")
    public ResponseEntity<ApiResponse<Product>> importMainStore(
            @PathVariable String code, @RequestBody ProductStockImportService.ImportRow row) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.importMainStore(row, code)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
