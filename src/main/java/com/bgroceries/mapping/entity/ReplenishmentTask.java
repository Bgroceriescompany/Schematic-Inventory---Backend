package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "replenishment_task", indexes = {
    @Index(name = "idx_rt_status", columnList = "status"),
    @Index(name = "idx_rt_assigned", columnList = "assigned_to"),
    @Index(name = "idx_rt_prod", columnList = "product_id"),
    @Index(name = "idx_rt_shelf", columnList = "shelf_location_id"),
    @Index(name = "idx_rt_created", columnList = "created_at")
})
public class ReplenishmentTask {

    @Id
    @Column(length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "shelf_location_id", nullable = false)
    private LocationCode shelfLocation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_location_id")
    private LocationCode sourceLocation;

    @Column(name = "suggested_qty", nullable = false)
    private Integer suggestedQty;

    @Column(name = "requested_qty", nullable = false)
    private Integer requestedQty;

    @Column(name = "confirmed_qty")
    private Integer confirmedQty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReplenishmentStatus status = ReplenishmentStatus.OPEN;

    @Column(name = "assigned_to", length = 100)
    private String assignedTo;

    @Column(name = "source_rack_scanned", nullable = false)
    private Boolean sourceRackScanned = false;

    @Column(name = "shelf_label_scanned", nullable = false)
    private Boolean shelfLabelScanned = false;

    @Column(name = "scanned_source_code", length = 100)
    private String scannedSourceCode;

    @Column(name = "scanned_shelf_code", length = 100)
    private String scannedShelfCode;

    @Column(name = "batch_no", length = 100)
    private String batchNo;

    @Column(name = "expiry_date", length = 50)
    private String expiryDate;

    @Column(name = "movement_id", length = 100)
    private String movementId;

    @Column(name = "refill_log_id", length = 100)
    private String refillLogId;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public ReplenishmentTask() {}

    @PrePersist
    public void onPrePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = ReplenishmentStatus.OPEN;
        if (sourceRackScanned == null) sourceRackScanned = false;
        if (shelfLabelScanned == null) shelfLabelScanned = false;
    }

    @PreUpdate
    public void onPreUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public LocationCode getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(LocationCode shelfLocation) { this.shelfLocation = shelfLocation; }

    public LocationCode getSourceLocation() { return sourceLocation; }
    public void setSourceLocation(LocationCode sourceLocation) { this.sourceLocation = sourceLocation; }

    public Integer getSuggestedQty() { return suggestedQty; }
    public void setSuggestedQty(Integer suggestedQty) { this.suggestedQty = suggestedQty; }

    public Integer getRequestedQty() { return requestedQty; }
    public void setRequestedQty(Integer requestedQty) { this.requestedQty = requestedQty; }

    public Integer getConfirmedQty() { return confirmedQty; }
    public void setConfirmedQty(Integer confirmedQty) { this.confirmedQty = confirmedQty; }

    public ReplenishmentStatus getStatus() { return status; }
    public void setStatus(ReplenishmentStatus status) { this.status = status; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public Boolean getSourceRackScanned() { return sourceRackScanned; }
    public void setSourceRackScanned(Boolean sourceRackScanned) { this.sourceRackScanned = sourceRackScanned; }

    public Boolean getShelfLabelScanned() { return shelfLabelScanned; }
    public void setShelfLabelScanned(Boolean shelfLabelScanned) { this.shelfLabelScanned = shelfLabelScanned; }

    public String getScannedSourceCode() { return scannedSourceCode; }
    public void setScannedSourceCode(String scannedSourceCode) { this.scannedSourceCode = scannedSourceCode; }

    public String getScannedShelfCode() { return scannedShelfCode; }
    public void setScannedShelfCode(String scannedShelfCode) { this.scannedShelfCode = scannedShelfCode; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getMovementId() { return movementId; }
    public void setMovementId(String movementId) { this.movementId = movementId; }

    public String getRefillLogId() { return refillLogId; }
    public void setRefillLogId(String refillLogId) { this.refillLogId = refillLogId; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
