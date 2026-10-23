package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.ExpiryReportItemDto;
import com.bgroceries.mapping.service.ExpiryReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/stock/expiry-report", "/api/reports/expiry"})
public class ExpiryReportController {

    private final ExpiryReportService expiryReportService;

    public ExpiryReportController(ExpiryReportService expiryReportService) {
        this.expiryReportService = expiryReportService;
    }

    /**
     * GET /api/stock/expiry-report?days=7/14/30
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpiryReportItemDto>>> getExpiryReport(
            @RequestParam(value = "days", defaultValue = "30") Integer days) {
        List<ExpiryReportItemDto> items = expiryReportService.getExpiryReport(days);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
}
