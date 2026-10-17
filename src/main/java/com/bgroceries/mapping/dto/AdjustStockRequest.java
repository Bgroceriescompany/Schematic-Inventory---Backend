package com.bgroceries.mapping.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AdjustStockRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    @NotNull(message = "New quantity is required")
    @Min(value = 0, message = "New quantity cannot be negative")
    private Integer newQty;

    private Integer countedQty;

    private String batchNo;
    private String refDoc;
    private String reason;
    private String userId;

    public AdjustStockRequest() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public Integer getNewQty() {
        return newQty != null ? newQty : countedQty;
    }
    public void setNewQty(Integer newQty) { this.newQty = newQty; }

    public Integer getCountedQty() { return countedQty != null ? countedQty : newQty; }
    public void setCountedQty(Integer countedQty) {
        this.countedQty = countedQty;
        if (this.newQty == null) {
            this.newQty = countedQty;
        }
    }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
