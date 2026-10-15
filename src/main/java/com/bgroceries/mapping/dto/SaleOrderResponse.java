package com.bgroceries.mapping.dto;

import java.util.List;

public class SaleOrderResponse {
    private String refDoc;
    private String status;
    private boolean idempotentReplay;
    private String message;
    private int totalItems;
    private int totalQty;
    private List<PickListItemDto> pickList;
    private List<StockMovementDto> movements;

    public SaleOrderResponse() {}

    public String getRefDoc() { return refDoc; }
    public void setRefDoc(String refDoc) { this.refDoc = refDoc; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isIdempotentReplay() { return idempotentReplay; }
    public void setIdempotentReplay(boolean idempotentReplay) { this.idempotentReplay = idempotentReplay; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }

    public int getTotalQty() { return totalQty; }
    public void setTotalQty(int totalQty) { this.totalQty = totalQty; }

    public List<PickListItemDto> getPickList() { return pickList; }
    public void setPickList(List<PickListItemDto> pickList) { this.pickList = pickList; }

    public List<StockMovementDto> getMovements() { return movements; }
    public void setMovements(List<StockMovementDto> movements) { this.movements = movements; }
}
