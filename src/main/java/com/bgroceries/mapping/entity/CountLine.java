package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "count_line", indexes = {
    @Index(name = "idx_count_line_session", columnList = "session_id"),
    @Index(name = "idx_count_line_loc", columnList = "location_id"),
    @Index(name = "idx_count_line_prod", columnList = "product_id"),
    @Index(name = "idx_count_line_status", columnList = "status")
})
public class CountLine {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "session_id", nullable = false, length = 64)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationCode location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "batch_no", length = 100)
    private String batchNo;

    @Column(name = "system_qty", nullable = false)
    private Integer systemQty = 0;

    @Column(name = "counted_qty")
    private Integer countedQty;

    @Column(name = "variance_qty")
    private Integer varianceQty = 0;

    @Column(name = "status", length = 50)
    private String status = "PENDING"; // PENDING, COUNTED, MATCHED, DISCREPANCY

    @Column(name = "notes", length = 255)
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public CountLine() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public LocationCode getLocation() { return location; }
    public void setLocation(LocationCode location) { this.location = location; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public Integer getSystemQty() { return systemQty != null ? systemQty : 0; }
    public void setSystemQty(Integer systemQty) { this.systemQty = systemQty; }

    public Integer getCountedQty() { return countedQty; }
    public void setCountedQty(Integer countedQty) { this.countedQty = countedQty; }

    public Integer getVarianceQty() { return varianceQty != null ? varianceQty : 0; }
    public void setVarianceQty(Integer varianceQty) { this.varianceQty = varianceQty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
