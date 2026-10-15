package com.bgroceries.mapping.dto;

import java.util.List;

public class SaleStockRequest {
    private String refDoc;
    private String orderSource = "POS"; // POS, WEB, APP
    private List<SaleOrderItemDto> items;
    private String operatorId;
    private String notes;

    public SaleStockRequest() {}

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getOrderSource() { return orderSource; }
    public void setOrderSource(String orderSource) { this.orderSource = orderSource; }

    public List<SaleOrderItemDto> getItems() { return items; }
    public void setItems(List<SaleOrderItemDto> items) { this.items = items; }

    public String getOperatorId() { return operatorId; }
    public void setOperatorId(String operatorId) { this.operatorId = operatorId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
