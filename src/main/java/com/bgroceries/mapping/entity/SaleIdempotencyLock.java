package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sale_idempotency_lock")
public class SaleIdempotencyLock {

    @Id
    @Column(name = "ref_doc", length = 100)
    private String refDoc;

    @Column(name = "status", nullable = false, length = 50)
    private String status = "COMPLETED";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public SaleIdempotencyLock() {}

    public SaleIdempotencyLock(String refDoc, String status) {
        this.refDoc = refDoc;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
