package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.ReplenishmentStatus;
import com.bgroceries.mapping.service.ReplenishmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/replenish", "/api/admin/replenish"})
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;

    public ReplenishmentController(ReplenishmentService replenishmentService) {
        this.replenishmentService = replenishmentService;
    }

    /**
     * GET /api/replenish/suggestions
     * Slots where shelf qty < min_qty and stock room has stock,
     * with suggested quantity (up to max_qty) and source rack ordered by oldest expiry first.
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<List<ReplenishSuggestionDto>>> getSuggestions() {
        List<ReplenishSuggestionDto> list = replenishmentService.getSuggestions();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    /**
     * GET /api/replenish/tasks
     */
    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<List<ReplenishmentTaskDto>>> getTasks(
            @RequestParam(value = "status", required = false) ReplenishmentStatus status,
            @RequestParam(value = "assignedTo", required = false) String assignedTo,
            @RequestParam(value = "productId", required = false) String productId,
            @RequestParam(value = "shelfLocId", required = false) String shelfLocId) {
        List<ReplenishmentTaskDto> tasks = replenishmentService.getTasks(status, assignedTo, productId, shelfLocId);
        return ResponseEntity.ok(ApiResponse.ok(tasks));
    }

    /**
     * POST /api/replenish/tasks
     */
    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> createTask(@Valid @RequestBody CreateReplenishTaskRequest req) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.createTask(req);
            return ResponseEntity.ok(ApiResponse.ok("Replenishment task created", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/assign
     */
    @PostMapping("/tasks/{id}/assign")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> assignTask(
            @PathVariable("id") String id,
            @RequestParam("assignedTo") String assignedTo) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.assignTask(id, assignedTo);
            return ResponseEntity.ok(ApiResponse.ok("Task assigned successfully", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/start
     */
    @PostMapping("/tasks/{id}/start")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> startTask(
            @PathVariable("id") String id,
            @RequestParam(value = "operator", defaultValue = "Stock Staff") String operator) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.startTask(id, operator);
            return ResponseEntity.ok(ApiResponse.ok("Task started", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/scan-source
     * Confirms that the stock-room rack barcode/QR was physically scanned.
     */
    @PostMapping("/tasks/{id}/scan-source")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> scanSource(
            @PathVariable("id") String id,
            @Valid @RequestBody ScanConfirmationRequest req) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.scanSourceRack(id, req.getScannedCode());
            return ResponseEntity.ok(ApiResponse.ok("Stock-room rack scan confirmed", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/scan-shelf
     * Confirms that the target shelf label barcode/QR was physically scanned.
     */
    @PostMapping("/tasks/{id}/scan-shelf")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> scanShelf(
            @PathVariable("id") String id,
            @Valid @RequestBody ScanConfirmationRequest req) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.scanShelfLabel(id, req.getScannedCode());
            return ResponseEntity.ok(ApiResponse.ok("Shelf label scan confirmed", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/complete
     * Completes task and executes REPLENISH movement.
     * Enforces that BOTH source rack AND shelf label have been scanned.
     */
    @PostMapping("/tasks/{id}/complete")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> completeTask(
            @PathVariable("id") String id,
            @RequestBody(required = false) CompleteReplenishTaskRequest req) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.completeTask(id, req);
            return ResponseEntity.ok(ApiResponse.ok("Replenishment task completed successfully", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Failed to complete task: " + e.getMessage()));
        }
    }

    /**
     * POST /api/replenish/tasks/{id}/cancel
     */
    @PostMapping("/tasks/{id}/cancel")
    public ResponseEntity<ApiResponse<ReplenishmentTaskDto>> cancelTask(
            @PathVariable("id") String id,
            @RequestParam(value = "reason", defaultValue = "Cancelled by user") String reason) {
        try {
            ReplenishmentTaskDto dto = replenishmentService.cancelTask(id, reason);
            return ResponseEntity.ok(ApiResponse.ok("Task cancelled", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
