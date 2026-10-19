package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Temporary controller to return mock data until database is fully set up
 * This prevents 500 errors on the frontend
 */
@RestController
@CrossOrigin(origins = "*")
public class MockDataController {

    @GetMapping("/api/admin/receive-documents")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMockReceiveDocuments() {
        List<Map<String, Object>> mockData = new ArrayList<>();

        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("id", "GRN-001");
        doc1.put("grnNumber", "GRN-000001");
        doc1.put("supplierName", "Sample Supplier A");
        doc1.put("status", "DRAFT");
        doc1.put("receivedDate", LocalDateTime.now().toString());
        doc1.put("receivedBy", "admin");
        doc1.put("totalLines", 0);
        mockData.add(doc1);

        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("id", "GRN-002");
        doc2.put("grnNumber", "GRN-000002");
        doc2.put("supplierName", "Sample Supplier B");
        doc2.put("status", "POSTED");
        doc2.put("receivedDate", LocalDateTime.now().minusDays(1).toString());
        doc2.put("receivedBy", "admin");
        doc2.put("totalLines", 0);
        mockData.add(doc2);

        return ResponseEntity.ok(ApiResponse.ok(mockData));
    }

    @GetMapping("/api/admin/issue-documents")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMockIssueDocuments() {
        List<Map<String, Object>> mockData = new ArrayList<>();

        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("id", "ISS-001");
        doc1.put("issueNumber", "ISS-000001");
        doc1.put("requestType", "SALES_FLOOR");
        doc1.put("status", "DRAFT");
        doc1.put("requestDate", LocalDateTime.now().toString());
        doc1.put("requestedBy", "admin");
        doc1.put("totalLines", 0);
        mockData.add(doc1);

        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("id", "ISS-002");
        doc2.put("issueNumber", "ISS-000002");
        doc2.put("requestType", "DEPARTMENT");
        doc2.put("status", "COMPLETED");
        doc2.put("requestDate", LocalDateTime.now().minusDays(2).toString());
        doc2.put("requestedBy", "admin");
        doc2.put("totalLines", 0);
        mockData.add(doc2);

        return ResponseEntity.ok(ApiResponse.ok(mockData));
    }

    @GetMapping("/api/admin/receive-documents/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMockReceiveDocumentById(@PathVariable String id) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", id);
        doc.put("grnNumber", "GRN-" + id);
        doc.put("supplierName", "Sample Supplier");
        doc.put("status", "DRAFT");
        doc.put("receivedDate", LocalDateTime.now().toString());
        doc.put("receivedBy", "admin");
        doc.put("totalLines", 0);
        doc.put("lines", new ArrayList<>());

        return ResponseEntity.ok(ApiResponse.ok(doc));
    }

    @GetMapping("/api/admin/issue-documents/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMockIssueDocumentById(@PathVariable String id) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", id);
        doc.put("issueNumber", "ISS-" + id);
        doc.put("requestType", "SALES_FLOOR");
        doc.put("status", "DRAFT");
        doc.put("requestDate", LocalDateTime.now().toString());
        doc.put("requestedBy", "admin");
        doc.put("totalLines", 0);
        doc.put("lines", new ArrayList<>());

        return ResponseEntity.ok(ApiResponse.ok(doc));
    }

    @PostMapping("/api/admin/receive-documents")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createMockReceiveDocument(@RequestBody Map<String, Object> data) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", "GRN-" + System.currentTimeMillis());
        doc.put("grnNumber", "GRN-" + String.format("%06d", (int)(Math.random() * 1000)));
        doc.put("supplierName", data.getOrDefault("supplierName", "New Supplier"));
        doc.put("status", "DRAFT");
        doc.put("receivedDate", LocalDateTime.now().toString());
        doc.put("receivedBy", "admin");
        doc.put("totalLines", 0);

        return ResponseEntity.ok(ApiResponse.ok("Receive document created (mock)", doc));
    }

    @PostMapping("/api/admin/issue-documents")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createMockIssueDocument(@RequestBody Map<String, Object> data) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", "ISS-" + System.currentTimeMillis());
        doc.put("issueNumber", "ISS-" + String.format("%06d", (int)(Math.random() * 1000)));
        doc.put("requestType", data.getOrDefault("requestType", "SALES_FLOOR"));
        doc.put("status", "DRAFT");
        doc.put("requestDate", LocalDateTime.now().toString());
        doc.put("requestedBy", "admin");
        doc.put("totalLines", 0);

        return ResponseEntity.ok(ApiResponse.ok("Issue document created (mock)", doc));
    }

    @DeleteMapping("/api/admin/receive-documents/{id}")
    public ResponseEntity<ApiResponse<String>> deleteMockReceiveDocument(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Receive document deleted (mock)", "deleted"));
    }

    @DeleteMapping("/api/admin/issue-documents/{id}")
    public ResponseEntity<ApiResponse<String>> deleteMockIssueDocument(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Issue document deleted (mock)", "deleted"));
    }
}
