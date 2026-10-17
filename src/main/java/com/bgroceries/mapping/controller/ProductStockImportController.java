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
}
