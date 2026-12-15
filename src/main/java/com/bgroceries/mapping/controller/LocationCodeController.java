package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/locations", "/api/mapping/locations"})
public class LocationCodeController {

    private final MappingService mappingService;

    public LocationCodeController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LocationCode>>> getAllLocations(@RequestParam(value = "area", required = false) String area) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getLocationCodesByArea(area)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LocationCode>> getLocationById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(mappingService.getLocationCodeById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<ApiResponse<LocationCode>> getLocationByCode(@PathVariable String code) {
        LocationCode loc = mappingService.getLocationCodeByCode(code);
        if (loc == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Location code not found: " + code));
        }
        return ResponseEntity.ok(ApiResponse.ok(loc));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<LocationCode>>> searchLocations(@RequestParam(value = "query", defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.searchLocationCodes(query)));
    }

    @GetMapping("/by-main-store/{code}")
    public ResponseEntity<ApiResponse<List<LocationCode>>> getLocationByMainStore(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getLocationCodesByMainStoreLocation(code)));
    }

    @GetMapping("/by-stock-room/{code}")
    public ResponseEntity<ApiResponse<List<LocationCode>>> getLocationByStockRoom(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getLocationCodesByStockRoomLocation(code)));
    }

    @GetMapping("/main-store")
    public ResponseEntity<ApiResponse<List<LocationCode>>> getMainStoreLocations() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getMainStoreLocationCodes()));
    }

    @GetMapping("/stock-room")
    public ResponseEntity<ApiResponse<List<LocationCode>>> getStockRoomLocations() {
        return ResponseEntity.ok(ApiResponse.ok(mappingService.getStockRoomLocationCodes()));
    }

    @PostMapping("/main-store")
    public ResponseEntity<ApiResponse<LocationCode>> createMainStoreLocation(@RequestBody LocationCode loc) {
        try {
            LocationCode saved = mappingService.saveMainStoreLocationCode(loc);
            return ResponseEntity.ok(ApiResponse.ok("Main Store location code created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save Main Store location code: " + e.getMessage()));
        }
    }

    @PostMapping("/stock-room")
    public ResponseEntity<ApiResponse<LocationCode>> createStockRoomLocation(@RequestBody LocationCode loc) {
        try {
            LocationCode saved = mappingService.saveStockRoomLocationCode(loc);
            return ResponseEntity.ok(ApiResponse.ok("Stock Room location code created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save Stock Room location code: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LocationCode>> createLocation(@RequestBody LocationCode loc) {
        try {
            LocationCode saved = mappingService.saveLocationCode(loc);
            return ResponseEntity.ok(ApiResponse.ok("Location code created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save location code: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LocationCode>> updateLocation(@PathVariable String id, @RequestBody LocationCode loc) {
        try {
            loc.setId(id);
            LocationCode saved = mappingService.saveLocationCode(loc);
            return ResponseEntity.ok(ApiResponse.ok("Location code updated", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to update location code: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(@PathVariable String id) {
        try {
            String result = mappingService.deleteLocationCode(id);
            return ResponseEntity.ok(ApiResponse.ok(result, null));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body(ApiResponse.error("This location is referenced by stock or transaction history. Move any stock first, then mark the location inactive to preserve its history."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete location code: " + e.getMessage()));
        }
    }
}
