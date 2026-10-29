package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.StockMovement;
import java.time.LocalDateTime;

public class StockMovementDto {
    private String id;
    private String productId;
    private String productSku;
    private String productName;
    private String fromLocationId;
    private String fromLocationCode;
    private String toLocationId;
    private String toLocationCode;
    private String fromLocationArea;
    private String toLocationArea;
    public String getFromLocationArea() { return fromLocationArea; }
    public void setFromLocationArea(String value) { fromLocationArea = value; }
    public String getToLocationArea() { return toLocationArea; }
    public void setToLocationArea(String value) { toLocationArea = value; }
    private Integer qty;
    private String type;
    private String refDoc;
    private String reason;
    private String userId;
    private String batchNo;
    private String expiryDate;
    private LocalDateTime createdAt;

    public StockMovementDto() {}

    public static StockMovementDto fromEntity(StockMovement m) {
        StockMovementDto dto = new StockMovementDto();
        dto.setId(m.getId());
        dto.setQty(m.getQty());
        dto.setType(m.getType());
        dto.setRefDoc(m.getRefDoc());
        dto.setReason(m.getReason());
        dto.setUserId(m.getUserId());
        dto.setBatchNo(m.getBatchNo());
        dto.setExpiryDate(m.getExpiryDate());
        dto.setCreatedAt(m.getCreatedAt());

        if (m.getProduct() != null) {
            dto.setProductId(m.getProduct().getId());
            dto.setProductSku(m.getProduct().getSku());
            dto.setProductName(m.getProduct().getNameEn());
        }

        if (m.getFromLocation() != null) {
            dto.setFromLocationId(m.getFromLocation().getId());
            dto.setFromLocationCode(m.getFromLocation().getCode());
            dto.setFromLocationArea(flowArea(m.getFromLocation()));
        }

        if (m.getToLocation() != null) {
            dto.setToLocationId(m.getToLocation().getId());
            dto.setToLocationCode(m.getToLocation().getCode());
            dto.setToLocationArea(flowArea(m.getToLocation()));
        }

        return dto;
    }

    private static String flowArea(com.bgroceries.mapping.entity.LocationCode location) {
        return "loc-staging-rcv".equals(location.getId()) || "RECEIVING-STAGE".equals(location.getCode())
                || "BG01-SR-RCV-A-B01-A".equals(location.getCode()) ? "RECEIVING" : location.getArea();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getFromLocationId() { return fromLocationId; }
    public void setFromLocationId(String fromLocationId) { this.fromLocationId = fromLocationId; }

    public String getFromLocationCode() { return fromLocationCode; }
    public void setFromLocationCode(String fromLocationCode) { this.fromLocationCode = fromLocationCode; }

    public String getToLocationId() { return toLocationId; }
    public void setToLocationId(String toLocationId) { this.toLocationId = toLocationId; }

    public String getToLocationCode() { return toLocationCode; }
    public void setToLocationCode(String toLocationCode) { this.toLocationCode = toLocationCode; }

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
