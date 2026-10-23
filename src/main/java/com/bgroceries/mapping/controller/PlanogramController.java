package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.service.PlanogramAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/planogram", "/api/admin/planogram"})
public class PlanogramController {

    private final PlanogramAssignmentService planogramAssignmentService;

    public PlanogramController(PlanogramAssignmentService planogramAssignmentService) {
        this.planogramAssignmentService = planogramAssignmentService;
    }

    /**
     * GET /api/planogram/assignments?locationId=&productId=&activeOnly=
     */
    @GetMapping("/assignments")
    public ResponseEntity<ApiResponse<List<PlanogramAssignmentDto>>> getAssignments(
            @RequestParam(value = "locationId", required = false) String locationId,
            @RequestParam(value = "productId", required = false) String productId,
            @RequestParam(value = "activeOnly", defaultValue = "false") boolean activeOnly) {
        List<PlanogramAssignmentDto> list = planogramAssignmentService.getAssignments(locationId, productId, activeOnly);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    /**
     * POST /api/planogram/assignments
     * Blocks overlapping validity for the same product and location.
     */
    @PostMapping("/assignments")
    public ResponseEntity<ApiResponse<PlanogramAssignmentDto>> createAssignment(
            @Valid @RequestBody CreatePlanogramAssignmentRequest req) {
        try {
            PlanogramAssignmentDto dto = planogramAssignmentService.createAssignment(req);
            return ResponseEntity.ok(ApiResponse.ok("Planogram assignment created", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * PUT /api/planogram/assignments/{id}
     */
    @PutMapping("/assignments/{id}")
    public ResponseEntity<ApiResponse<PlanogramAssignmentDto>> updateAssignment(
            @PathVariable("id") String id,
            @Valid @RequestBody UpdatePlanogramAssignmentRequest req) {
        try {
            PlanogramAssignmentDto dto = planogramAssignmentService.updateAssignment(id, req);
            return ResponseEntity.ok(ApiResponse.ok("Planogram assignment updated", dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * DELETE /api/planogram/assignments/{id}
     */
    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(@PathVariable("id") String id) {
        try {
            planogramAssignmentService.deleteAssignment(id);
            return ResponseEntity.ok(ApiResponse.ok("Planogram assignment deleted", null));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET /api/planogram/grid?zone=&aisle=
     * Returns visual grid of bays x levels for manager editor.
     */
    @GetMapping("/grid")
    public ResponseEntity<ApiResponse<PlanogramGridDto>> getGrid(
            @RequestParam(value = "zone", required = false) String zone,
            @RequestParam(value = "aisle", required = false) String aisle) {
        PlanogramGridDto grid = planogramAssignmentService.getGrid(zone, aisle);
        return ResponseEntity.ok(ApiResponse.ok(grid));
    }

    /**
     * GET /api/planogram/reports/unassigned-products
     * Products without a location assignment.
     */
    @GetMapping("/reports/unassigned-products")
    public ResponseEntity<ApiResponse<List<Product>>> getUnassignedProducts() {
        List<Product> products = planogramAssignmentService.getUnassignedProducts();
        return ResponseEntity.ok(ApiResponse.ok(products));
    }

    /**
     * GET /api/planogram/reports/empty-locations
     * Store locations with no products assigned.
     */
    @GetMapping("/reports/empty-locations")
    public ResponseEntity<ApiResponse<List<LocationCode>>> getEmptyLocations() {
        List<LocationCode> locations = planogramAssignmentService.getEmptyLocations();
        return ResponseEntity.ok(ApiResponse.ok(locations));
    }
}
