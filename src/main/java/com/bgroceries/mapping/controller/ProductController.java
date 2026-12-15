package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.dto.ProductDeletionResult;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashSet;

@RestController
@RequestMapping({"/api/products", "/api/admin/products"})
public class ProductController {

    private final MappingService mappingService;

    public ProductController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllProducts()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getProductById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam(value = "query", defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.searchProducts(query)));
    }

    @GetMapping("/by-sku/{sku}")
    public ResponseEntity<ApiResponse<Product>> getProductBySku(@PathVariable String sku) {
        Product product = mappingService.findProductBySku(sku);
        if (product == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product not found for SKU: " + sku));
        }
        return ResponseEntity.ok(ApiResponse.ok(product));
    }

    @GetMapping("/by-barcode/{barcode}")
    public ResponseEntity<ApiResponse<Product>> getProductByBarcode(@PathVariable String barcode) {
        Product product = mappingService.findProductByBarcode(barcode);
        if (product == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product not found for barcode: " + barcode));
        }
        return ResponseEntity.ok(ApiResponse.ok(product));
    }

    @GetMapping("/by-main-store-location/{code}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByMainStoreLocation(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.findProductsByMainStoreLocationCode(code)));
    }

    @GetMapping("/by-stock-room-location/{code}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByStockRoomLocation(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.findProductsByStockRoomLocationCode(code)));
    }

    @GetMapping("/by-location/{code}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByLocation(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.findProductsByLocationCode(code)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody SaveProductRequest req) {
        try {
            Product product = mappingService.saveProduct(req);
            return ResponseEntity.ok(ApiResponse.ok("Product saved successfully", product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(@PathVariable String id, @RequestBody SaveProductRequest req) {
        try {
            req.setId(id);
            Product product = mappingService.saveProduct(req);
            return ResponseEntity.ok(ApiResponse.ok("Product updated successfully", product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<ApiResponse<ProductDeletionResult>> deleteProducts(@RequestBody List<String> ids) {
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(id -> id == null || id.isBlank())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Select valid product IDs to delete"));
        }
        var deleted = new ArrayList<ProductDeletionResult.Item>();
        var failed = new ArrayList<ProductDeletionResult.Item>();
        for (String id : new LinkedHashSet<>(ids)) {
            Product product = null;
            try {
                product = mappingService.getProductById(id);
                mappingService.deleteProduct(id);
                deleted.add(new ProductDeletionResult.Item(id, product.getSku(), product.getNameEn(), ""));
            } catch (Exception error) {
                failed.add(new ProductDeletionResult.Item(id, product == null ? "" : product.getSku(),
                        product == null ? id : product.getNameEn(), "Could not delete product"));
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(new ProductDeletionResult(deleted, failed)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id) {
        try {
            mappingService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.ok("Product deleted successfully", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
