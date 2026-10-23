package com.bgroceries.mapping.dto;

public class PickListItemDto {
    private int walkingSequence;
    private String productId;
    private String productName;
    private String sku;
    private String locationId;
    private String locationCode;
    private String canonicalCode;
    private String staffGuideName;
    private String zone;
    private String aisle;
    private String bay;
    private String shelf;
    private String batchNo;
    private String expiryDate;
    private int pickQty;
    private String temperatureClass;

    public PickListItemDto() {}

    public int getWalkingSequence() { return walkingSequence; }
    public void setWalkingSequence(int walkingSequence) { this.walkingSequence = walkingSequence; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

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

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public int getPickQty() { return pickQty; }
    public void setPickQty(int pickQty) { this.pickQty = pickQty; }

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }
}
