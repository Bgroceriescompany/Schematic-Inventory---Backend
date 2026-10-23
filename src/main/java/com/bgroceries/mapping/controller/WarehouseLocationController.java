package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/api/warehouse-locations", "/api/mapping/warehouse-locations"})
public class WarehouseLocationController {
    private final MappingService service;
    public WarehouseLocationController(MappingService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LocationCode>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(service.getLocationCodesByArea("WAREHOUSE")));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<LocationCode>>> search(@RequestParam(value = "query", defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResponse.ok(service.searchLocationCodes(query).stream()
                .filter(location -> "WAREHOUSE".equals(location.getArea())).toList()));
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<ApiResponse<LocationCode>> byCode(@PathVariable String code) {
        LocationCode location = service.getLocationCodeByCode(code, "WAREHOUSE");
        return location == null ? ResponseEntity.badRequest().body(ApiResponse.error("Warehouse location not found"))
                : ResponseEntity.ok(ApiResponse.ok(location));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LocationCode>> get(@PathVariable String id) {
        try { return ResponseEntity.ok(ApiResponse.ok(service.getLocationCodeById(id, "WAREHOUSE"))); }
        catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage())); }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LocationCode>> create(@RequestBody LocationCode location) {
        try { return ResponseEntity.ok(ApiResponse.ok(service.saveWarehouseLocationCode(location))); }
        catch (Exception ex) { return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage())); }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LocationCode>> update(@PathVariable String id, @RequestBody LocationCode location) {
        try {
            service.getLocationCodeById(id, "WAREHOUSE");
            location.setId(id);
            return ResponseEntity.ok(ApiResponse.ok(service.saveWarehouseLocationCode(location)));
        } catch (Exception ex) { return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage())); }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        try {
            service.deleteLocationCode(id, "WAREHOUSE");
            return ResponseEntity.ok(ApiResponse.ok("Warehouse location deleted", null));
        } catch (Exception ex) { return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage())); }
    }
}
