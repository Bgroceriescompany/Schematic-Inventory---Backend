package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.CountLine;

public class CycleCountLineDto {
    private String id;
    private String sessionId;
    private String locationId;
    private String locationCode;
    private String canonicalCode;
    private String staffGuideName;
    private String zone;
    private String aisle;
    private String bay;
    private String shelf;
    private String productId;
    private String productName;
    private String sku;
    private String batchNo;
    private int systemQty;
    private Integer countedQty;
    private int varianceQty;
    private String status;
    private String notes;

    public CycleCountLineDto() {}

    public static CycleCountLineDto fromEntity(CountLine line) {
        if (line == null) return null;
        CycleCountLineDto dto = new CycleCountLineDto();
        dto.setId(line.getId());
        dto.setSessionId(line.getSessionId());
        if (line.getLocation() != null) {
            dto.setLocationId(line.getLocation().getId());
            dto.setLocationCode(line.getLocation().getCode());
            dto.setCanonicalCode(line.getLocation().getCanonicalCode());
            dto.setStaffGuideName(line.getLocation().getStaffGuideName());
            dto.setZone(line.getLocation().getZone());
            dto.setAisle(line.getLocation().getAisle());
            dto.setBay(line.getLocation().getBay());
            dto.setShelf(line.getLocation().getShelf());
        }
        if (line.getProduct() != null) {
            dto.setProductId(line.getProduct().getId());
            dto.setProductName(line.getProduct().getNameEn());
            dto.setSku(line.getProduct().getSku());
        }
        dto.setBatchNo(line.getBatchNo());
        dto.setSystemQty(line.getSystemQty());
        dto.setCountedQty(line.getCountedQty());
        dto.setVarianceQty(line.getVarianceQty());
        dto.setStatus(line.getStatus());
        dto.setNotes(line.getNotes());
        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getCanonicalCode() { return canonicalCode; }
    public void setCanonicalCode(String canonicalCode) { this.canonicalCode = canonicalCode; }

    public String getStaffGuideName() { return staffGuideName; }
    public void setStaffGuideName(String staffGuideName) { this.staffGuideName = staffGuideName; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getAisle() { return aisle; }
    public void setAisle(String aisle) { this.aisle = aisle; }

    public String getBay() { return bay; }
    public void setBay(String bay) { this.bay = bay; }

    public String getShelf() { return shelf; }
    public void setShelf(String shelf) { this.shelf = shelf; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public int getSystemQty() { return systemQty; }
    public void setSystemQty(int systemQty) { this.systemQty = systemQty; }

    public Integer getCountedQty() { return countedQty; }
    public void setCountedQty(Integer countedQty) { this.countedQty = countedQty; }

    public int getVarianceQty() { return varianceQty; }
    public void setVarianceQty(int varianceQty) { this.varianceQty = varianceQty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
