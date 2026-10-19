package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfer_lines")
public class TransferLine {

    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id", nullable = false)
    private TransferOrder transferOrder;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "product_sku", length = 100)
    private String productSku;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "requested_qty", nullable = false)
    private Integer requestedQty;

    @Column(name = "shipped_qty")
    private Integer shippedQty = 0;

    @Column(name = "received_qty")
    private Integer receivedQty = 0;

    @Column(name = "variance_qty")
    private Integer varianceQty = 0;

    @Column(name = "batch_no", length = 100)
    private String batchNo;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "from_bin_location", length = 100)
    private String fromBinLocation;

    @Column(name = "to_bin_location", length = 100)
    private String toBinLocation;

    @Column(length = 50)
    private String status = "PENDING";

    @Column(length = 255)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movement_id_out")
    private StockMovement movementOut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movement_id_in")
    private StockMovement movementIn;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (id == null || id.isEmpty()) {
            id = "TRL-" + java.util.UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TransferOrder getTransferOrder() { return transferOrder; }
    public void setTransferOrder(TransferOrder transferOrder) { this.transferOrder = transferOrder; }

    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getRequestedQty() { return requestedQty; }
    public void setRequestedQty(Integer requestedQty) { this.requestedQty = requestedQty; }

    public Integer getShippedQty() { return shippedQty; }
    public void setShippedQty(Integer shippedQty) { this.shippedQty = shippedQty; }

    public Integer getReceivedQty() { return receivedQty; }
    public void setReceivedQty(Integer receivedQty) { this.receivedQty = receivedQty; }

    public Integer getVarianceQty() { return varianceQty; }
    public void setVarianceQty(Integer varianceQty) { this.varianceQty = varianceQty; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getFromBinLocation() { return fromBinLocation; }
    public void setFromBinLocation(String fromBinLocation) { this.fromBinLocation = fromBinLocation; }

    public String getToBinLocation() { return toBinLocation; }
    public void setToBinLocation(String toBinLocation) { this.toBinLocation = toBinLocation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public StockMovement getMovementOut() { return movementOut; }
    public void setMovementOut(StockMovement movementOut) { this.movementOut = movementOut; }

    public StockMovement getMovementIn() { return movementIn; }
    public void setMovementIn(StockMovement movementIn) { this.movementIn = movementIn; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
