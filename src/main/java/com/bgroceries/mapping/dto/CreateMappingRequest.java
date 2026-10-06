package com.bgroceries.mapping.dto;

public class CreateMappingRequest {
    private String storeBlockId;
    private String stockBlockId;

    public CreateMappingRequest() {}
    public CreateMappingRequest(String storeBlockId, String stockBlockId) {
        this.storeBlockId = storeBlockId;
        this.stockBlockId = stockBlockId;
    }

    public String getStoreBlockId() { return storeBlockId; }
    public void setStoreBlockId(String storeBlockId) { this.storeBlockId = storeBlockId; }

    public String getStockBlockId() { return stockBlockId; }
    public void setStockBlockId(String stockBlockId) { this.stockBlockId = stockBlockId; }
}
