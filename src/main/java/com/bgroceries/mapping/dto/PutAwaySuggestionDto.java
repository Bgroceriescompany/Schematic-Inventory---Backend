package com.bgroceries.mapping.dto;

import java.util.List;

public class PutAwaySuggestionDto {
    private String productId;
    private String productName;
    private String sku;
    private String stagingLocationId;
    private int stagingQty;
    private String batchNo;
    private String expiryDate;
    private String temperatureClass;
    private List<SuggestedSlotDto> suggestions;

    public PutAwaySuggestionDto() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getStagingLocationId() { return stagingLocationId; }
    public void setStagingLocationId(String stagingLocationId) { this.stagingLocationId = stagingLocationId; }

    public int getStagingQty() { return stagingQty; }
    public void setStagingQty(int stagingQty) { this.stagingQty = stagingQty; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

    public List<SuggestedSlotDto> getSuggestions() { return suggestions; }
    public void setSuggestions(List<SuggestedSlotDto> suggestions) { this.suggestions = suggestions; }
}
