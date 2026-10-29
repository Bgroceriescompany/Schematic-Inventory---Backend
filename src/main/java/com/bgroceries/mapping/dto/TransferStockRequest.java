package com.bgroceries.mapping.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TransferStockRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotBlank(message = "Source location ID is required")
    private String fromLocationId;

    @NotBlank(message = "Destination location ID is required")
    private String toLocationId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer qty;

    private String batchNo;
    private String refDoc;
    private String reason;
    private String userId;
    private String type; // TRANSFER or REPLENISH
    private String photoProofUrl;

    public String getPhotoProofUrl() { return photoProofUrl; }
    public void setPhotoProofUrl(String photoProofUrl) { this.photoProofUrl = photoProofUrl; }

    public TransferStockRequest() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getFromLocationId() { return fromLocationId; }
    public void setFromLocationId(String fromLocationId) { this.fromLocationId = fromLocationId; }

    public String getToLocationId() { return toLocationId; }
    public void setToLocationId(String toLocationId) { this.toLocationId = toLocationId; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type != null ? type : "TRANSFER"; }
    public void setType(String type) { this.type = type; }
}
