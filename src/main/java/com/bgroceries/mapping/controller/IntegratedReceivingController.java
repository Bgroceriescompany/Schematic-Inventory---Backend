package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.entity.ReceivingDocument;
import com.bgroceries.mapping.service.ReceivingService;
import com.bgroceries.mapping.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/receiving")
@CrossOrigin(origins = "*")
public class IntegratedReceivingController {

    @Autowired
    private ReceivingService receivingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReceivingDocument>>> getAllReceivingDocuments() {
        List<ReceivingDocument> documents = receivingService.getAllReceivingDocuments();
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReceivingDocument>> getReceivingDocumentById(@PathVariable String id) {
        return receivingService.getReceivingDocumentById(id)
            .map(doc -> ResponseEntity.ok(ApiResponse.success(doc)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/grn/{grnNumber}")
    public ResponseEntity<ApiResponse<ReceivingDocument>> getByGrnNumber(@PathVariable String grnNumber) {
        return receivingService.getReceivingDocumentByGrnNumber(grnNumber)
            .map(doc -> ResponseEntity.ok(ApiResponse.success(doc)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ReceivingDocument>>> getByStatus(@PathVariable String status) {
        List<ReceivingDocument> documents = receivingService.getReceivingDocumentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReceivingDocument>> createReceivingDocument(
        @RequestBody ReceivingDocument receivingDocument) {
        ReceivingDocument created = receivingService.createReceivingDocument(receivingDocument);
        return ResponseEntity.ok(ApiResponse.success(created, "Receiving document created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReceivingDocument>> updateReceivingDocument(
        @PathVariable String id, @RequestBody ReceivingDocument receivingDocument) {
        ReceivingDocument updated = receivingService.updateReceivingDocument(id, receivingDocument);
        return ResponseEntity.ok(ApiResponse.success(updated, "Receiving document updated successfully"));
    }

    @PostMapping("/{id}/post")
    public ResponseEntity<ApiResponse<ReceivingDocument>> postReceivingDocument(
        @PathVariable String id, @RequestParam String postedBy) {
        ReceivingDocument posted = receivingService.postReceivingDocument(id, postedBy);
        return ResponseEntity.ok(ApiResponse.success(posted, "Receiving document posted and stock updated"));
    }
}
