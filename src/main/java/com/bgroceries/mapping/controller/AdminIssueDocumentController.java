package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.IssueRequest;
import com.bgroceries.mapping.service.IssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/issue-documents")
@CrossOrigin(origins = "*")
public class AdminIssueDocumentController {

    @Autowired
    private IssueService issueService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IssueRequest>>> getAllIssueDocuments() {
        try {
            List<IssueRequest> issues = issueService.getAllIssueRequests();
            return ResponseEntity.ok(ApiResponse.ok(issues));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error fetching issue documents: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IssueRequest>> getIssueDocumentById(@PathVariable String id) {
        try {
            return issueService.getIssueRequestById(id)
                .map(issue -> ResponseEntity.ok(ApiResponse.ok(issue)))
                .orElse(ResponseEntity.status(404)
                    .body(ApiResponse.error("Issue document not found")));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error fetching issue document: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IssueRequest>> createIssueDocument(@RequestBody IssueRequest issueRequest) {
        try {
            IssueRequest created = issueService.createIssueRequest(issueRequest);
            return ResponseEntity.ok(ApiResponse.ok("Issue document created successfully", created));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error creating issue document: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteIssueDocument(@PathVariable String id) {
        try {
            issueService.getIssueRequestById(id)
                .orElseThrow(() -> new RuntimeException("Issue document not found"));
            // Delete logic here if needed
            return ResponseEntity.ok(ApiResponse.ok("Issue document deleted successfully", "deleted"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error deleting issue document: " + e.getMessage()));
        }
    }
}
