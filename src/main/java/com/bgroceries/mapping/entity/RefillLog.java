package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "refill_logs", indexes = {
    @Index(name = "idx_refill_loc_code", columnList = "location_code"),
    @Index(name = "idx_refill_created_at", columnList = "created_at"),
    @Index(name = "idx_refill_sku", columnList = "product_sku"),
    @Index(name = "idx_refill_area", columnList = "area"),
    @Index(name = "idx_refill_main_store_loc", columnList = "main_store_location_code"),
    @Index(name = "idx_refill_stock_room_loc", columnList = "stock_room_location_code")
})
public class RefillLog {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "location_code", nullable = false, length = 100)
    private String locationCode;

    @Column(name = "main_store_location_code", length = 100)
    private String mainStoreLocationCode;

    @Column(name = "stock_room_location_code", length = 100)
    private String stockRoomLocationCode;

    @Column(name = "movement_id", length = 64)
    private String movementId;

    @Column(name = "area", length = 50)
    private String area = "STORE"; // STORE | STOCK_ROOM

    @Column(name = "product_id", length = 64)
    private String productId;

    @Column(name = "product_sku", length = 100)
    private String productSku;

    @Column(name = "product_name", length = 255)
    private String productName;

    @Column(name = "barcode", length = 100)
    private String barcode;

    @Column(name = "quantity")
    private Integer quantity = 0;

    @Column(name = "previous_stock")
    private Integer previousStock = 0;

    @Column(name = "new_stock")
    private Integer newStock = 0;

    @Column(name = "batch_lot", length = 100)
    private String batchLot;

    @Column(name = "po_number", length = 100)
    private String poNumber;

    @Column(name = "supplier_name", length = 255)
    private String supplierName;

    @Column(name = "expiry_date", length = 50)
    private String expiryDate;

    @Column(name = "operator", length = 100)
    private String operator;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "photo_proof_url", columnDefinition = "TEXT")
    private String photoProofUrl;

    @Column(name = "action_type", length = 50)
    private String actionType = "REFILL"; // REFILL | ADD_PRODUCT | INITIAL_STOCK | TRANSFER | ADJUST

    @Column(name = "verification_status", length = 50)
    private String verificationStatus = "VERIFIED"; // VERIFIED | PENDING | REJECTED

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public RefillLog() {
        this.createdAt = LocalDateTime.now();
    }

    public RefillLog(String id, String locationCode, String area, String productId, String productSku,
                     String productName, Integer quantity, Integer previousStock, Integer newStock,
                     String batchLot, String operator, String notes) {
        this.id = id;
        this.locationCode = locationCode;
        this.area = area != null ? area : "STORE";
        this.productId = productId;
        this.productSku = productSku;
        this.productName = productName;
        this.quantity = quantity;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.batchLot = batchLot;
        this.operator = operator;
        this.notes = notes;
        this.actionType = "REFILL";
        this.verificationStatus = "VERIFIED";
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void onPrePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public String getMovementId() { return movementId; }
    public void setMovementId(String movementId) { this.movementId = movementId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getMainStoreLocationCode() {
        if (mainStoreLocationCode != null && !mainStoreLocationCode.isBlank()) return mainStoreLocationCode;
        if ("STORE".equalsIgnoreCase(area)) return locationCode;
        return null;
    }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStockRoomLocationCode() {
        if (stockRoomLocationCode != null && !stockRoomLocationCode.isBlank()) return stockRoomLocationCode;
        if ("STOCK_ROOM".equalsIgnoreCase(area) || "WAREHOUSE".equalsIgnoreCase(area)) return locationCode;
        return null;
    }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    public String getMainStoreLocation() { return getMainStoreLocationCode(); }
    public void setMainStoreLocation(String s) { setMainStoreLocationCode(s); }

    public String getStockRoomLocation() { return getStockRoomLocationCode(); }
    public void setStockRoomLocation(String s) { setStockRoomLocationCode(s); }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Integer getPreviousStock() { return previousStock; }
    public void setPreviousStock(Integer previousStock) { this.previousStock = previousStock; }

    public Integer getNewStock() { return newStock; }
    public void setNewStock(Integer newStock) { this.newStock = newStock; }

    public String getBatchLot() { return batchLot; }
    public void setBatchLot(String batchLot) { this.batchLot = batchLot; }

    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String poNumber) { this.poNumber = poNumber; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getPhotoProofUrl() { return photoProofUrl; }
    public void setPhotoProofUrl(String photoProofUrl) { this.photoProofUrl = photoProofUrl; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

