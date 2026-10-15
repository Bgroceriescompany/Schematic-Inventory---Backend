package com.bgroceries.mapping.dto;

public class SuggestedSlotDto {
    private String locationId;
    private String code;
    private String canonicalCode;
    private String staffGuideName;
    private String aisle;
    private String bay;
    private String shelf;
    private String temperatureClass;
    private int currentStockQty;
    private boolean isLinked;
    private int matchScore; // 100 for linked, 80 for same product, 50 for empty

    public SuggestedSlotDto() {}

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getCanonicalCode() { return canonicalCode; }
    public void setCanonicalCode(String canonicalCode) { this.canonicalCode = canonicalCode; }

    public String getStaffGuideName() { return staffGuideName; }
    public void setStaffGuideName(String staffGuideName) { this.staffGuideName = staffGuideName; }

    public String getAisle() { return aisle; }
    public void setAisle(String aisle) { this.aisle = aisle; }

    public String getBay() { return bay; }
    public void setBay(String bay) { this.bay = bay; }

    public String getShelf() { return shelf; }
    public void setShelf(String shelf) { this.shelf = shelf; }

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

    public int getCurrentStockQty() { return currentStockQty; }
    public void setCurrentStockQty(int currentStockQty) { this.currentStockQty = currentStockQty; }

    public boolean isLinked() { return isLinked; }
    public void setLinked(boolean isLinked) { this.isLinked = isLinked; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
}
