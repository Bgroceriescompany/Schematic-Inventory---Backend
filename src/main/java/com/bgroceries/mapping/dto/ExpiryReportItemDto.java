package com.bgroceries.mapping.dto;

public class ExpiryReportItemDto {
    private String productId;
    private String productName;
    private String sku;
    private String locationId;
    private String locationCode;
    private String canonicalCode;
    private String staffGuideName;
    private String zone;
    private String area; // STORE or STOCK_ROOM
    private String batchNo;
    private String expiryDate;
    private long daysRemaining;
    private String status; // EXPIRED, CRITICAL (<=7), WARNING (<=14), UPCOMING (<=30)
    private int qty;
    private String temperatureClass;

    public ExpiryReportItemDto() {}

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

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public long getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }
}
