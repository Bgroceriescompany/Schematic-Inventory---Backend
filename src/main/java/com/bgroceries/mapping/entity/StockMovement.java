package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movement", indexes = {
    @Index(name = "idx_mov_product_id", columnList = "product_id"),
    @Index(name = "idx_mov_from_loc", columnList = "from_location_id"),
    @Index(name = "idx_mov_to_loc", columnList = "to_location_id"),
    @Index(name = "idx_mov_type", columnList = "type"),
    @Index(name = "idx_mov_created_at", columnList = "created_at"),
    @Index(name = "idx_mov_ref_doc", columnList = "ref_doc")
})
public class StockMovement {

    public enum MovementType {
        RECEIVE,
        PUTAWAY,
        REPLENISH,
        TRANSFER,
        SALE,
        ADJUST,
        DAMAGE,
        ISSUE
    }

    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_location_id")
    private LocationCode fromLocation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_location_id")
    private LocationCode toLocation;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "ref_doc", length = 100)
    private String refDoc;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "user_id", length = 64)
    private String userId;

    @Column(name = "batch_no", length = 100)
    private String batchNo;

    @Column(name = "expiry_date", length = 50)
    private String expiryDate;

    @Column(name = "document_type", length = 50)
    private String documentType;

    @Column(name = "document_id", length = 64)
    private String documentId;

    @Column(name = "document_number", length = 100)
    private String documentNumber;

    @Column(name = "line_id", length = 64)
    private String lineId;

    @Column(name = "unit_cost", precision = 15, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "total_cost", precision = 15, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StockMovement() {
        this.createdAt = LocalDateTime.now();
    }

    public StockMovement(String id, Product product, LocationCode fromLocation, LocationCode toLocation,
                         Integer qty, String type, String refDoc, String reason, String userId) {
        this.id = id;
        this.product = product;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.qty = qty;
        this.type = type;
        this.refDoc = refDoc;
        this.reason = reason;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void onPrePersist() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.id == null || this.id.isEmpty()) {
            this.id = "MOV-" + java.util.UUID.randomUUID().toString();
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public LocationCode getFromLocation() { return fromLocation; }
    public void setFromLocation(LocationCode fromLocation) { this.fromLocation = fromLocation; }

    public LocationCode getToLocation() { return toLocation; }
    public void setToLocation(LocationCode toLocation) { this.toLocation = toLocation; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }

    public String getLineId() { return lineId; }
    public void setLineId(String lineId) { this.lineId = lineId; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
