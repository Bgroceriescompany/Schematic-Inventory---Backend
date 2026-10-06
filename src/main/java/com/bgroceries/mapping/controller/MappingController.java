package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mapping")
public class MappingController {

    private final MappingService mappingService;

    public MappingController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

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

    @PostMapping("/zones")
    public ResponseEntity<ApiResponse<Zone>> addZone(@RequestBody Map<String, String> body) {
        try {
            String area = body.getOrDefault("area", "STORE");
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

    @DeleteMapping("/floors/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFloor(@PathVariable String id) {
        try {
            mappingService.deleteFloor(id);
            return ResponseEntity.ok(ApiResponse.ok("Floor deleted", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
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

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<Product>> saveProduct(@RequestBody SaveProductRequest req) {
        try {
            Product product = mappingService.saveProduct(req);
            return ResponseEntity.ok(ApiResponse.ok("Product saved", product));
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
    public ResponseEntity<ApiResponse<MappingStateDto>> reset() {
        try {
            mappingService.resetAll();
            return ResponseEntity.ok(ApiResponse.ok("All data reset", mappingService.getState()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to reset: " + e.getMessage()));
        }
    }
}
