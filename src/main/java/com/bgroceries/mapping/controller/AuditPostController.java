package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.dto.ApiResponse;
import com.bgroceries.mapping.entity.AuditPost;
import com.bgroceries.mapping.repository.AuditPostRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/audit-posts", "/api/audit-logs"})
public class AuditPostController {

    private final AuditPostRepository auditPostRepository;

    public AuditPostController(AuditPostRepository auditPostRepository) {
        this.auditPostRepository = auditPostRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuditPost>>> getAll(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "locationCode", required = false) String locationCode,
            @RequestParam(value = "query", required = false) String query) {

        if (query != null && !query.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(auditPostRepository.search(query.trim())));
        }
        if (type != null && !type.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(auditPostRepository.findByTypeOrderByCreatedAtDesc(type.trim())));
        }
        if (status != null && !status.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(auditPostRepository.findByStatusOrderByCreatedAtDesc(status.trim())));
        }
        if (locationCode != null && !locationCode.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(auditPostRepository.findByLocationCodeOrderByCreatedAtDesc(locationCode.trim())));
        }

        return ResponseEntity.ok(ApiResponse.ok(auditPostRepository.findAllByOrderByCreatedAtDesc()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuditPost>> getById(@PathVariable String id) {
        Optional<AuditPost> found = auditPostRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Audit post not found: " + id));
        }
        return ResponseEntity.ok(ApiResponse.ok(found.get()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AuditPost>> createAuditPost(@RequestBody AuditPost post) {
        try {
            if (post.getId() == null || post.getId().trim().isEmpty()) {
                post.setId("AUD-" + (1000 + (int)(Math.random() * 9000)));
            }
            if (post.getCreatedAt() == null) {
                post.setCreatedAt(LocalDateTime.now());
            }
            AuditPost saved = auditPostRepository.save(post);
            return ResponseEntity.ok(ApiResponse.ok("Audit post created", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to save audit post: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AuditPost>> updateAuditPost(@PathVariable String id, @RequestBody AuditPost post) {
        Optional<AuditPost> found = auditPostRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Audit post not found: " + id));
        }
        post.setId(id);
        AuditPost saved = auditPostRepository.save(post);
        return ResponseEntity.ok(ApiResponse.ok("Audit post updated", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAuditPost(@PathVariable String id) {
        try {
            auditPostRepository.deleteById(id);
            return ResponseEntity.ok(ApiResponse.ok("Audit post deleted", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete audit post: " + e.getMessage()));
        }
    }
}
