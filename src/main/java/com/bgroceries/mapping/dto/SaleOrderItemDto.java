package com.bgroceries.mapping.dto;

public class SaleOrderItemDto {
    private String productId;
    private String sku;
    private Integer qty;
    private String shelfLocationId; // Optional preference

    public SaleOrderItemDto() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public String getShelfLocationId() { return shelfLocationId; }
    public void setShelfLocationId(String shelfLocationId) { this.shelfLocationId = shelfLocationId; }
}
