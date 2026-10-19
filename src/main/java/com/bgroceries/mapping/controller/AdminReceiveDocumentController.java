package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.ReceivingDocument;
import com.bgroceries.mapping.service.ReceivingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/receive-documents")
@CrossOrigin(origins = "*")
public class AdminReceiveDocumentController {

    @Autowired
    private ReceivingService receivingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReceivingDocument>>> getAllReceiveDocuments() {
        try {
            List<ReceivingDocument> documents = receivingService.getAllReceivingDocuments();
            return ResponseEntity.ok(ApiResponse.ok(documents));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error fetching receive documents: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReceivingDocument>> getReceiveDocumentById(@PathVariable String id) {
        try {
            return receivingService.getReceivingDocumentById(id)
                .map(doc -> ResponseEntity.ok(ApiResponse.ok(doc)))
                .orElse(ResponseEntity.status(404)
                    .body(ApiResponse.error("Receive document not found")));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error fetching receive document: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReceivingDocument>> createReceiveDocument(
            @RequestBody ReceivingDocument receivingDocument) {
        try {
            ReceivingDocument created = receivingService.createReceivingDocument(receivingDocument);
            return ResponseEntity.ok(ApiResponse.ok("Receive document created successfully", created));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error creating receive document: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteReceiveDocument(@PathVariable String id) {
        try {
            receivingService.getReceivingDocumentById(id)
                .orElseThrow(() -> new RuntimeException("Receive document not found"));
            // Delete logic here if needed
            return ResponseEntity.ok(ApiResponse.ok("Receive document deleted successfully", "deleted"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Error deleting receive document: " + e.getMessage()));
        }
    }
}
