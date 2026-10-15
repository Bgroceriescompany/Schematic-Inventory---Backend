package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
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
        DAMAGE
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
    private String type; // RECEIVE, PUTAWAY, REPLENISH, TRANSFER, SALE, ADJUST, DAMAGE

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
    }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
