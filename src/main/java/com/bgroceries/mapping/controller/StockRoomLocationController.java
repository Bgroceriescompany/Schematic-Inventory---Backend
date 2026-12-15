package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.StockRoomLocationCodeDto;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/api/stock-room-locations", "/api/mapping/stock-room-locations"})
public class StockRoomLocationController {

    private final MappingService mappingService;

    public StockRoomLocationController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StockRoomLocationCodeDto>>> getAllStockRoomLocations() {
        List<StockRoomLocationCodeDto> list = mappingService.getStockRoomLocationCodes().stream()
                .map(StockRoomLocationCodeDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StockRoomLocationCodeDto>> getStockRoomLocationById(@PathVariable String id) {
        try {
            LocationCode loc = mappingService.getLocationCodeById(id, "STOCK_ROOM");
            return ResponseEntity.ok(ApiResponse.ok(StockRoomLocationCodeDto.fromEntity(loc)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<ApiResponse<StockRoomLocationCodeDto>> getStockRoomLocationByCode(@PathVariable String code) {
        LocationCode loc = mappingService.getLocationCodeByCode(code, "STOCK_ROOM");
        if (loc == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Stock Room location code not found: " + code));
        }
        return ResponseEntity.ok(ApiResponse.ok(StockRoomLocationCodeDto.fromEntity(loc)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<StockRoomLocationCodeDto>>> searchStockRoomLocations(
            @RequestParam(value = "query", defaultValue = "") String query) {
        List<StockRoomLocationCodeDto> list = mappingService.searchStockRoomLocationCodes(query).stream()
                .map(StockRoomLocationCodeDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockRoomLocationCodeDto>> createStockRoomLocation(@RequestBody StockRoomLocationCodeDto dto) {
        try {
            LocationCode entity = dto.toEntity();
            LocationCode saved = mappingService.saveStockRoomLocationCode(entity);
            return ResponseEntity.ok(ApiResponse.ok("Stock Room location code created successfully", StockRoomLocationCodeDto.fromEntity(saved)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save Stock Room location code: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StockRoomLocationCodeDto>> updateStockRoomLocation(
            @PathVariable String id,
            @RequestBody StockRoomLocationCodeDto dto) {
        try {
            dto.setId(id);
            LocationCode entity = dto.toEntity();
            LocationCode saved = mappingService.saveStockRoomLocationCode(entity);
            return ResponseEntity.ok(ApiResponse.ok("Stock Room location code updated successfully", StockRoomLocationCodeDto.fromEntity(saved)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to update Stock Room location code: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStockRoomLocation(@PathVariable String id) {
        try {
            String result = mappingService.deleteLocationCode(id, "STOCK_ROOM");
            return ResponseEntity.ok(ApiResponse.ok(result, null));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body(ApiResponse.error("This location is referenced by stock or transaction history. Move any stock first, then mark the location inactive to preserve its history."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete Stock Room location code: " + e.getMessage()));
        }
    }
}
