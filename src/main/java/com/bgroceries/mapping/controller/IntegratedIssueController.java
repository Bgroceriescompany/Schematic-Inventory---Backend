package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.entity.IssueRequest;
import com.bgroceries.mapping.service.IssueService;
import com.bgroceries.mapping.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/issues")
@CrossOrigin(origins = "*")
public class IntegratedIssueController {

    @Autowired
    private IssueService issueService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IssueRequest>>> getAllIssueRequests() {
        List<IssueRequest> issues = issueService.getAllIssueRequests();
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IssueRequest>> getIssueRequestById(@PathVariable String id) {
        return issueService.getIssueRequestById(id)
            .map(issue -> ResponseEntity.ok(ApiResponse.success(issue)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<IssueRequest>>> getByStatus(@PathVariable String status) {
        List<IssueRequest> issues = issueService.getIssueRequestsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IssueRequest>> createIssueRequest(@RequestBody IssueRequest issueRequest) {
        IssueRequest created = issueService.createIssueRequest(issueRequest);
        return ResponseEntity.ok(ApiResponse.success(created, "Issue request created successfully"));
    }

    @PostMapping("/{id}/issue")
    public ResponseEntity<ApiResponse<IssueRequest>> issueProducts(
        @PathVariable String id, @RequestParam String issuedBy) {
        IssueRequest issued = issueService.issueProducts(id, issuedBy);
        return ResponseEntity.ok(ApiResponse.success(issued, "Products issued and stock updated"));
    }
}
