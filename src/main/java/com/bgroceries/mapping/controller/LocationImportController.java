package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.ConfirmImportRequest;
import com.bgroceries.mapping.dto.DryRunImportResult;
import com.bgroceries.mapping.dto.ImportLocationRowDto;
import com.bgroceries.mapping.service.CanonicalCodeService;
import com.bgroceries.mapping.service.LocationImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/locations")
public class LocationImportController {

    private final LocationImportService importService;
    private final CanonicalCodeService canonicalCodeService;

    public LocationImportController(LocationImportService importService,
                                    CanonicalCodeService canonicalCodeService) {
        this.importService = importService;
        this.canonicalCodeService = canonicalCodeService;
    }

    @PostMapping("/import/dry-run")
    public ResponseEntity<ApiResponse<DryRunImportResult>> dryRun(@RequestBody List<ImportLocationRowDto> rows) {
        try {
            DryRunImportResult result = importService.dryRun(rows);
            return ResponseEntity.ok(ApiResponse.ok(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Dry run validation failed: " + e.getMessage()));
        }
    }

    @PostMapping("/import/confirm")
    public ResponseEntity<ApiResponse<Map<String, Object>>> confirmImport(@RequestBody ConfirmImportRequest req) {
        try {
            Map<String, Object> result = importService.confirmImport(req);
            return ResponseEntity.ok(ApiResponse.ok(result));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Import failed: " + e.getMessage()));
        }
    }

    @GetMapping("/canonical-config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCanonicalConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("storePrefix", canonicalCodeService.getStorePrefix());
        config.put("patternTemplate", canonicalCodeService.getPatternTemplate());
        config.put("regexPattern", canonicalCodeService.getRegexPattern());
        config.put("formatDescription", "BG01-<ZONE>-<FIXTURE>-<FACE>-B<bay>-<LEVEL>[-P<pos>]");
        config.put("zoneRules", "2-4 uppercase letters, no spaces, no symbols");
        config.put("levelRules", "Letter starting from bottom shelf A upward (A, B, C...)");
        config.put("bayRules", "2-digit zero-padded number (e.g. B01, B02...)");
        return ResponseEntity.ok(ApiResponse.ok(config));
    }
}
