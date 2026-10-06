package com.bgroceries.mapping.dto;

public class AssignProductRequest {
    private String productId;

    public AssignProductRequest() {}
    public AssignProductRequest(String productId) { this.productId = productId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
}
