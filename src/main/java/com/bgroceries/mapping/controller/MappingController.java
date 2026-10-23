package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mapping")
public class MappingController {

    private final MappingService mappingService;

    public MappingController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    // ==========================================
    // State, Import, Seed, Reset
    // ==========================================
    @GetMapping("/state")
    public ResponseEntity<ApiResponse<MappingStateDto>> getState() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getState()));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<MappingStateDto>> generate(@RequestBody GenerateStructureRequest req) {
        try {
            mappingService.generateStructure(req);
            return ResponseEntity.ok(ApiResponse.ok("Structure generated", mappingService.getState()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/seed")
    public ResponseEntity<ApiResponse<MappingStateDto>> seed() {
        try {
            mappingService.seedDefaultData();
            return ResponseEntity.ok(ApiResponse.ok("Default data seeded", mappingService.getState()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to seed: " + e.getMessage()));
        }
    }

    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<MappingStateDto>> reset(@RequestParam(required = false) String area) {
        try {
            if (area != null && !area.trim().isEmpty() && !"ALL".equalsIgnoreCase(area.trim())) {
                mappingService.resetArea(area.trim().toUpperCase());
                return ResponseEntity.ok(ApiResponse.ok("Data reset for area: " + area.trim().toUpperCase(), mappingService.getState()));
            }
            mappingService.resetAll();
            return ResponseEntity.ok(ApiResponse.ok("All data reset", mappingService.getState()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to reset: " + e.getMessage()));
        }
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<MappingStateDto>> importState(@RequestBody MappingStateDto state) {
        try {
            mappingService.importState(state);
            return ResponseEntity.ok(ApiResponse.ok("Planogram imported successfully", mappingService.getState()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to import: " + e.getMessage()));
        }
    }

    // ==========================================
    // Zones
    // ==========================================
    @GetMapping("/zones")
    public ResponseEntity<ApiResponse<List<Zone>>> getAllZones() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllZones()));
    }

    @GetMapping("/zones/{id}")
    public ResponseEntity<ApiResponse<Zone>> getZoneById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getZoneById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/zones")
    public ResponseEntity<ApiResponse<Zone>> addZone(@RequestBody Map<String, String> body) {
        try {
            String area = body != null ? body.getOrDefault("area", "STORE") : "STORE";
            Zone zone = mappingService.addZone(area);
            return ResponseEntity.ok(ApiResponse.ok("Zone created", zone));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/zones/{id}")
    public ResponseEntity<ApiResponse<Zone>> renameZone(@PathVariable String id, @RequestBody RenameRequest req) {
        try {
            Zone zone = mappingService.renameZone(id, req.getNameEn(), req.getNameKm());
            return ResponseEntity.ok(ApiResponse.ok("Zone updated", zone));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/zones/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteZone(@PathVariable String id) {
        try {
            mappingService.deleteZone(id);
            return ResponseEntity.ok(ApiResponse.ok("Zone deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Tables
    // ==========================================
    @GetMapping("/tables")
    public ResponseEntity<ApiResponse<List<StoreTable>>> getAllTables() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllTables()));
    }

    @GetMapping("/tables/{id}")
    public ResponseEntity<ApiResponse<StoreTable>> getTableById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getTableById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/tables/by-zone/{zoneId}")
    public ResponseEntity<ApiResponse<List<StoreTable>>> getTablesByZoneId(@PathVariable String zoneId) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getTablesByZoneId(zoneId)));
    }

    @PostMapping("/tables")
    public ResponseEntity<ApiResponse<StoreTable>> addTable(@RequestBody Map<String, String> body) {
        try {
            String zoneId = body.get("zoneId");
            StoreTable table = mappingService.addTable(zoneId);
            return ResponseEntity.ok(ApiResponse.ok("Table created", table));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<ApiResponse<StoreTable>> renameTable(@PathVariable String id, @RequestBody RenameRequest req) {
        try {
            StoreTable table = mappingService.renameTable(id, req.getNameEn(), req.getNameKm());
            return ResponseEntity.ok(ApiResponse.ok("Table updated", table));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTable(@PathVariable String id) {
        try {
            mappingService.deleteTable(id);
            return ResponseEntity.ok(ApiResponse.ok("Table deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Floors
    // ==========================================
    @GetMapping("/floors")
    public ResponseEntity<ApiResponse<List<Floor>>> getAllFloors() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllFloors()));
    }

    @GetMapping("/floors/{id}")
    public ResponseEntity<ApiResponse<Floor>> getFloorById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getFloorById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/floors/by-table/{tableId}")
    public ResponseEntity<ApiResponse<List<Floor>>> getFloorsByTableId(@PathVariable String tableId) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getFloorsByTableId(tableId)));
    }

    @PostMapping("/floors")
    public ResponseEntity<ApiResponse<Floor>> addFloor(@RequestBody Map<String, String> body) {
        try {
            String tableId = body.get("tableId");
            Floor floor = mappingService.addFloor(tableId);
            return ResponseEntity.ok(ApiResponse.ok("Floor created", floor));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/floors/{id}")
    public ResponseEntity<ApiResponse<Floor>> renameFloor(@PathVariable String id, @RequestBody RenameRequest req) {
        try {
            Floor floor = mappingService.renameFloor(id, req.getNameEn(), req.getNameKm());
            return ResponseEntity.ok(ApiResponse.ok("Floor updated", floor));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/floors/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFloor(@PathVariable String id) {
        try {
            mappingService.deleteFloor(id);
            return ResponseEntity.ok(ApiResponse.ok("Floor deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Blocks
    // ==========================================
    @GetMapping("/blocks")
    public ResponseEntity<ApiResponse<List<Block>>> getAllBlocks() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllBlocks()));
    }

    @GetMapping("/blocks/{id}")
    public ResponseEntity<ApiResponse<Block>> getBlockById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getBlockById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/blocks/by-floor/{floorId}")
    public ResponseEntity<ApiResponse<List<Block>>> getBlocksByFloorId(@PathVariable String floorId) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getBlocksByFloorId(floorId)));
    }

    @GetMapping("/blocks/by-code/{code}")
    public ResponseEntity<ApiResponse<Block>> getBlockByCode(@PathVariable String code) {
        Block block = mappingService.findBlockByCode(code);
        if (block == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Block not found for code: " + code));
        }
        return ResponseEntity.ok(ApiResponse.ok(block));
    }

    @GetMapping("/blocks/scan")
    public ResponseEntity<ApiResponse<Block>> scanBlock(@RequestParam("code") String code) {
        Block block = mappingService.findBlockByCode(code);
        if (block == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Scanned location code not found: " + code));
        }
        return ResponseEntity.ok(ApiResponse.ok("Scanned location matched", block));
    }

    @GetMapping("/blocks/search")
    public ResponseEntity<ApiResponse<List<Block>>> searchBlocks(@RequestParam(value = "query", defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.searchBlocks(query)));
    }

    @PostMapping("/blocks")
    public ResponseEntity<ApiResponse<Block>> addBlock(@RequestBody Map<String, String> body) {
        try {
            String floorId = body.get("floorId");
            Block block = mappingService.addBlock(floorId);
            return ResponseEntity.ok(ApiResponse.ok("Block created", block));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/blocks/{id}")
    public ResponseEntity<ApiResponse<Block>> updateBlock(@PathVariable String id, @RequestBody SaveBlockRequest req) {
        try {
            Block block = mappingService.updateBlock(id, req);
            return ResponseEntity.ok(ApiResponse.ok("Block updated", block));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/blocks/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBlock(@PathVariable String id) {
        try {
            mappingService.deleteBlock(id);
            return ResponseEntity.ok(ApiResponse.ok("Block deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/blocks/{id}/product")
    public ResponseEntity<ApiResponse<Block>> setBlockProduct(@PathVariable String id, @RequestBody AssignProductRequest req) {
        try {
            Block block = mappingService.setBlockProduct(id, req.getProductId());
            return ResponseEntity.ok(ApiResponse.ok("Product assigned to block", block));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Products
    // ==========================================
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllProducts()));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getProductById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam(value = "query", defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.searchProducts(query)));
    }

    @GetMapping("/products/by-sku/{sku}")
    public ResponseEntity<ApiResponse<Product>> getProductBySku(@PathVariable String sku) {
        Product product = mappingService.findProductBySku(sku);
        if (product == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product not found for SKU: " + sku));
        }
        return ResponseEntity.ok(ApiResponse.ok(product));
    }

    @GetMapping("/products/by-barcode/{barcode}")
    public ResponseEntity<ApiResponse<Product>> getProductByBarcode(@PathVariable String barcode) {
        Product product = mappingService.findProductByBarcode(barcode);
        if (product == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Product not found for barcode: " + barcode));
        }
        return ResponseEntity.ok(ApiResponse.ok(product));
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<Product>> saveProduct(@RequestBody SaveProductRequest req) {
        try {
            Product product = mappingService.saveProduct(req);
            return ResponseEntity.ok(ApiResponse.ok("Product saved", product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(@PathVariable String id, @RequestBody SaveProductRequest req) {
        try {
            req.setId(id);
            Product product = mappingService.saveProduct(req);
            return ResponseEntity.ok(ApiResponse.ok("Product updated", product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id) {
        try {
            mappingService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.ok("Product deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Slot Mappings
    // ==========================================
    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<SlotMapping>>> getAllMappings() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getAllMappings()));
    }

    @GetMapping("/slots/{id}")
    public ResponseEntity<ApiResponse<SlotMapping>> getMappingById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getMappingById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/slots")
    public ResponseEntity<ApiResponse<SlotMapping>> createMapping(@RequestBody CreateMappingRequest req) {
        try {
            SlotMapping mapping = mappingService.createMapping(req.getStoreBlockId(), req.getStockBlockId());
            return ResponseEntity.ok(ApiResponse.ok("Mapping created", mapping));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/slots/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMapping(@PathVariable String id) {
        try {
            mappingService.deleteMapping(id);
            return ResponseEntity.ok(ApiResponse.ok("Mapping deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
