package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.MainStoreLocationCodeDto;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/api/main-store-locations", "/api/mapping/main-store-locations"})
public class MainStoreLocationController {

    private final MappingService mappingService;

    public MainStoreLocationController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MainStoreLocationCodeDto>>> getAllMainStoreLocations() {
        List<MainStoreLocationCodeDto> list = mappingService.getMainStoreLocationCodes().stream()
                .map(MainStoreLocationCodeDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MainStoreLocationCodeDto>> getMainStoreLocationById(@PathVariable String id) {
        try {
            LocationCode loc = mappingService.getLocationCodeById(id, "STORE");
            return ResponseEntity.ok(ApiResponse.ok(MainStoreLocationCodeDto.fromEntity(loc)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<ApiResponse<MainStoreLocationCodeDto>> getMainStoreLocationByCode(@PathVariable String code) {
        LocationCode loc = mappingService.getLocationCodeByCode(code, "STORE");
        if (loc == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Main Store location code not found: " + code));
        }
        return ResponseEntity.ok(ApiResponse.ok(MainStoreLocationCodeDto.fromEntity(loc)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MainStoreLocationCodeDto>>> searchMainStoreLocations(
            @RequestParam(value = "query", defaultValue = "") String query) {
        List<MainStoreLocationCodeDto> list = mappingService.searchMainStoreLocationCodes(query).stream()
                .map(MainStoreLocationCodeDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MainStoreLocationCodeDto>> createMainStoreLocation(@RequestBody MainStoreLocationCodeDto dto) {
        try {
            LocationCode entity = dto.toEntity();
            LocationCode saved = mappingService.saveMainStoreLocationCode(entity);
            return ResponseEntity.ok(ApiResponse.ok("Main Store location code created successfully", MainStoreLocationCodeDto.fromEntity(saved)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save Main Store location code: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MainStoreLocationCodeDto>> updateMainStoreLocation(
            @PathVariable String id,
            @RequestBody MainStoreLocationCodeDto dto) {
        try {
            dto.setId(id);
            LocationCode entity = dto.toEntity();
            LocationCode saved = mappingService.saveMainStoreLocationCode(entity);
            return ResponseEntity.ok(ApiResponse.ok("Main Store location code updated successfully", MainStoreLocationCodeDto.fromEntity(saved)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to update Main Store location code: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMainStoreLocation(@PathVariable String id) {
        try {
            String result = mappingService.deleteLocationCode(id, "STORE");
            return ResponseEntity.ok(ApiResponse.ok(result, null));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body(ApiResponse.error("This location is referenced by stock or transaction history. Move any stock first, then mark the location inactive to preserve its history."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete Main Store location code: " + e.getMessage()));
        }
    }
}
