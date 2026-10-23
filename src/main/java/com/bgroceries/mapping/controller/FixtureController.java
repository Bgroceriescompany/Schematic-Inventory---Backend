package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.FixtureDto;
import com.bgroceries.mapping.dto.GenerateLocationsRequest;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.service.FixtureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fixtures")
public class FixtureController {

    private final FixtureService fixtureService;

    public FixtureController(FixtureService fixtureService) {
        this.fixtureService = fixtureService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FixtureDto>>> getAllFixtures() {
        return ResponseEntity.ok(ApiResponse.ok(fixtureService.getAllFixtures()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FixtureDto>> getFixtureById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(fixtureService.getFixtureById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FixtureDto>> createFixture(@RequestBody FixtureDto dto) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(fixtureService.createFixture(dto)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FixtureDto>> updateFixture(@PathVariable String id, @RequestBody FixtureDto dto) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(fixtureService.updateFixture(id, dto)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFixture(@PathVariable String id) {
        try {
            fixtureService.deleteFixture(id);
            return ResponseEntity.ok(ApiResponse.ok(null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/generate-locations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateLocations(@PathVariable String id,
                                                                             @RequestBody(required = false) GenerateLocationsRequest req) {
        try {
            if (req == null) {
                req = new GenerateLocationsRequest();
            }
            req.setFixtureId(id);
            List<LocationCode> generated = fixtureService.generateLocations(id, req);
            Map<String, Object> resp = new HashMap<>();
            resp.put("generatedCount", generated.size());
            resp.put("locations", generated);
            return ResponseEntity.ok(ApiResponse.ok(resp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
