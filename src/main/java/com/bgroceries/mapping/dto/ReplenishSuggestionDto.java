package com.bgroceries.mapping.dto;

public class ReplenishSuggestionDto {
    private String productId;
    private String productSku;
    private String productNameEn;
    private String productNameKm;
    private String productBarcode;
    private String productUnit;
    private String temperatureClass;
    private String shelfLocationId;
    private String shelfLocationCode;
    private String shelfLocationFullCode;
    private String shelfAisle;
    private String shelfBay;
    private String shelfLevel;
    private Integer currentShelfQty;
    private Integer minQty;
    private Integer maxQty;
    private Integer suggestedQty;
    private String sourceLocationId;
    private String sourceLocationCode;
    private String sourceLocationFullCode;
    private String batchNo;
    private String expiryDate;
    private Integer stockRoomAvailableQty;

    public ReplenishSuggestionDto() {}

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

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

    public String getShelfLocationId() { return shelfLocationId; }
    public void setShelfLocationId(String shelfLocationId) { this.shelfLocationId = shelfLocationId; }

    public String getShelfLocationCode() { return shelfLocationCode; }
    public void setShelfLocationCode(String shelfLocationCode) { this.shelfLocationCode = shelfLocationCode; }

    public String getShelfLocationFullCode() { return shelfLocationFullCode; }
    public void setShelfLocationFullCode(String shelfLocationFullCode) { this.shelfLocationFullCode = shelfLocationFullCode; }

    public String getShelfAisle() { return shelfAisle; }
    public void setShelfAisle(String shelfAisle) { this.shelfAisle = shelfAisle; }

    public String getShelfBay() { return shelfBay; }
    public void setShelfBay(String shelfBay) { this.shelfBay = shelfBay; }

    public String getShelfLevel() { return shelfLevel; }
    public void setShelfLevel(String shelfLevel) { this.shelfLevel = shelfLevel; }

    public Integer getCurrentShelfQty() { return currentShelfQty; }
    public void setCurrentShelfQty(Integer currentShelfQty) { this.currentShelfQty = currentShelfQty; }

    public Integer getMinQty() { return minQty; }
    public void setMinQty(Integer minQty) { this.minQty = minQty; }

    public Integer getMaxQty() { return maxQty; }
    public void setMaxQty(Integer maxQty) { this.maxQty = maxQty; }

    public Integer getSuggestedQty() { return suggestedQty; }
    public void setSuggestedQty(Integer suggestedQty) { this.suggestedQty = suggestedQty; }

    public String getSourceLocationId() { return sourceLocationId; }
    public void setSourceLocationId(String sourceLocationId) { this.sourceLocationId = sourceLocationId; }

    public String getSourceLocationCode() { return sourceLocationCode; }
    public void setSourceLocationCode(String sourceLocationCode) { this.sourceLocationCode = sourceLocationCode; }

    public String getSourceLocationFullCode() { return sourceLocationFullCode; }
    public void setSourceLocationFullCode(String sourceLocationFullCode) { this.sourceLocationFullCode = sourceLocationFullCode; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public Integer getStockRoomAvailableQty() { return stockRoomAvailableQty; }
    public void setStockRoomAvailableQty(Integer stockRoomAvailableQty) { this.stockRoomAvailableQty = stockRoomAvailableQty; }
}
