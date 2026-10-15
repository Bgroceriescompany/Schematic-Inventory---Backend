package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.ReplenishmentStatus;
import com.bgroceries.mapping.entity.ReplenishmentTask;
import java.time.LocalDateTime;

public class ReplenishmentTaskDto {
    private String id;
    private String productId;
    private String productSku;
    private String productNameEn;
    private String productNameKm;
    private String productBarcode;
    private String productUnit;
    private String shelfLocationId;
    private String shelfLocationCode;
    private String shelfLocationFullCode;
    private String sourceLocationId;
    private String sourceLocationCode;
    private String sourceLocationFullCode;
    private Integer suggestedQty;
    private Integer requestedQty;
    private Integer confirmedQty;
    private ReplenishmentStatus status;
    private String assignedTo;
    private Boolean sourceRackScanned;
    private Boolean shelfLabelScanned;
    private String scannedSourceCode;
    private String scannedShelfCode;
    private String batchNo;
    private String expiryDate;
    private String movementId;
    private String refillLogId;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    public ReplenishmentTaskDto() {}

    public static ReplenishmentTaskDto fromEntity(ReplenishmentTask task) {
        ReplenishmentTaskDto dto = new ReplenishmentTaskDto();
        dto.setId(task.getId());
        dto.setSuggestedQty(task.getSuggestedQty());
        dto.setRequestedQty(task.getRequestedQty());
        dto.setConfirmedQty(task.getConfirmedQty());
        dto.setStatus(task.getStatus());
        dto.setAssignedTo(task.getAssignedTo());
        dto.setSourceRackScanned(task.getSourceRackScanned());
        dto.setShelfLabelScanned(task.getShelfLabelScanned());
        dto.setScannedSourceCode(task.getScannedSourceCode());
        dto.setScannedShelfCode(task.getScannedShelfCode());
        dto.setBatchNo(task.getBatchNo());
        dto.setExpiryDate(task.getExpiryDate());
        dto.setMovementId(task.getMovementId());
        dto.setRefillLogId(task.getRefillLogId());
        dto.setVersion(task.getVersion());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        dto.setCompletedAt(task.getCompletedAt());

        if (task.getProduct() != null) {
            dto.setProductId(task.getProduct().getId());
            dto.setProductSku(task.getProduct().getSku());
            dto.setProductNameEn(task.getProduct().getNameEn());
            dto.setProductNameKm(task.getProduct().getNameKm());
            dto.setProductBarcode(task.getProduct().getBarcode());
            dto.setProductUnit(task.getProduct().getUnit());
        }

        if (task.getShelfLocation() != null) {
            dto.setShelfLocationId(task.getShelfLocation().getId());
            dto.setShelfLocationCode(task.getShelfLocation().getCode());
            dto.setShelfLocationFullCode(task.getShelfLocation().getFullCode());
        }

        if (task.getSourceLocation() != null) {
            dto.setSourceLocationId(task.getSourceLocation().getId());
            dto.setSourceLocationCode(task.getSourceLocation().getCode());
            dto.setSourceLocationFullCode(task.getSourceLocation().getFullCode());
        }

        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductNameEn() { return productNameEn; }
    public void setProductNameEn(String productNameEn) { this.productNameEn = productNameEn; }

    public String getProductNameKm() { return productNameKm; }
    public void setProductNameKm(String productNameKm) { this.productNameKm = productNameKm; }

    public String getProductBarcode() { return productBarcode; }
    public void setProductBarcode(String productBarcode) { this.productBarcode = productBarcode; }

    public String getProductUnit() { return productUnit; }
    public void setProductUnit(String productUnit) { this.productUnit = productUnit; }

    public String getShelfLocationId() { return shelfLocationId; }
    public void setShelfLocationId(String shelfLocationId) { this.shelfLocationId = shelfLocationId; }

    public String getShelfLocationCode() { return shelfLocationCode; }
    public void setShelfLocationCode(String shelfLocationCode) { this.shelfLocationCode = shelfLocationCode; }

    public String getShelfLocationFullCode() { return shelfLocationFullCode; }
    public void setShelfLocationFullCode(String shelfLocationFullCode) { this.shelfLocationFullCode = shelfLocationFullCode; }

    public String getSourceLocationId() { return sourceLocationId; }
    public void setSourceLocationId(String sourceLocationId) { this.sourceLocationId = sourceLocationId; }

    public String getSourceLocationCode() { return sourceLocationCode; }
    public void setSourceLocationCode(String sourceLocationCode) { this.sourceLocationCode = sourceLocationCode; }

    public String getSourceLocationFullCode() { return sourceLocationFullCode; }
    public void setSourceLocationFullCode(String sourceLocationFullCode) { this.sourceLocationFullCode = sourceLocationFullCode; }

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
