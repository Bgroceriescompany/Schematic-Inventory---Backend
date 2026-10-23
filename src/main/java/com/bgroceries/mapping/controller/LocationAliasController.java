package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.LocationAliasDto;
import com.bgroceries.mapping.dto.ResolvedLocationDto;
import com.bgroceries.mapping.service.LocationAliasService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/locations")
public class LocationAliasController {

    private final LocationAliasService aliasService;

    public LocationAliasController(LocationAliasService aliasService) {
        this.aliasService = aliasService;
    }

    @GetMapping("/resolve")
    public ResponseEntity<ApiResponse<ResolvedLocationDto>> resolveLocation(@RequestParam("code") String code) {
        try {
            ResolvedLocationDto resolved = aliasService.resolveCode(code);
            return ResponseEntity.ok(ApiResponse.ok(resolved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{locationId}/aliases")
    public ResponseEntity<ApiResponse<List<LocationAliasDto>>> getAliases(@PathVariable String locationId) {
        return ResponseEntity.ok(ApiResponse.ok(aliasService.getAliasesForLocation(locationId)));
    }

    @PostMapping("/{locationId}/aliases")
    public ResponseEntity<ApiResponse<LocationAliasDto>> addAlias(@PathVariable String locationId,
                                                                  @RequestBody Map<String, String> body) {
        try {
            String aliasCode = body.get("aliasCode");
            String scheme = body.getOrDefault("scheme", "CUSTOM");
            LocationAliasDto created = aliasService.registerAlias(locationId, aliasCode, scheme);
            return ResponseEntity.ok(ApiResponse.ok(created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
