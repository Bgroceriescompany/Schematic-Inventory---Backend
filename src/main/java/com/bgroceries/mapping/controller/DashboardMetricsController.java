package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.dto.DashboardMetricsDto;
import com.bgroceries.mapping.service.DashboardMetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/stock/dashboard-metrics", "/api/dashboard/metrics"})
public class DashboardMetricsController {

    private final DashboardMetricsService dashboardMetricsService;

    public DashboardMetricsController(DashboardMetricsService dashboardMetricsService) {
        this.dashboardMetricsService = dashboardMetricsService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardMetricsDto>> getMetrics() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardMetricsService.getMetrics()));
    }
}
