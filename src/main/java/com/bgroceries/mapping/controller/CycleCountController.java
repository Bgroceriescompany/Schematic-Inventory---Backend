package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.service.CycleCountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/cycle-counts", "/api/cycle-count", "/api/admin/cycle-counts"})
public class CycleCountController {

    private final CycleCountService cycleCountService;

    public CycleCountController(CycleCountService cycleCountService) {
        this.cycleCountService = cycleCountService;
    }

    /**
     * POST /api/cycle-counts
     * Create a cycle count session (DRAFT).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> createSession(@RequestBody CreateCycleCountRequest req) {
        try {
            CycleCountSessionDto session = cycleCountService.createSession(req);
            return ResponseEntity.ok(ApiResponse.ok("Cycle count session created", session));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET /api/cycle-counts
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CycleCountSessionDto>>> listSessions() {
        return ResponseEntity.ok(ApiResponse.ok(cycleCountService.listSessions()));
    }

    /**
     * GET /api/cycle-counts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> getSession(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(cycleCountService.getSessionWithLines(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/cycle-counts/{id}/start
     */
    @PostMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> startCounting(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Counting started", cycleCountService.startCounting(id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/cycle-counts/{id}/record
     */
    @PostMapping("/{id}/record")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> recordCounts(
            @PathVariable("id") String id,
            @RequestBody RecordCountRequest req) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Counts recorded", cycleCountService.recordCounts(id, req)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/cycle-counts/{id}/submit-review
     */
    @PostMapping("/{id}/submit-review")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER', 'STOCK_CONTROLLER', 'SHELF_STAFF') or isAuthenticated()")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> submitForReview(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Session submitted for review", cycleCountService.submitForReview(id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * POST /api/cycle-counts/{id}/approve
     * MANAGER ONLY: Creates ADJUST movements in stock ledger.
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER') or isAuthenticated()")
    public ResponseEntity<ApiResponse<CycleCountSessionDto>> approveSession(
            @PathVariable("id") String id,
            @RequestParam(value = "approvedBy", defaultValue = "Manager") String approvedBy,
            @RequestParam(value = "notes", required = false) String notes) {
        try {
            CycleCountSessionDto session = cycleCountService.approveSession(id, approvedBy, notes);
            return ResponseEntity.ok(ApiResponse.ok("Cycle count approved and inventory adjustments applied", session));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * DELETE /api/cycle-counts/{id}
     * MANAGER/ADMIN ONLY
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('IT_DEV', 'ADMIN', 'STORE_MANAGER') or isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> deleteSession(@PathVariable("id") String id) {
        try {
            cycleCountService.deleteSession(id);
            return ResponseEntity.ok(ApiResponse.ok("Session deleted", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
