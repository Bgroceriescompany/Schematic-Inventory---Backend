package com.bgroceries.mapping.dto;

public class CompleteReplenishTaskRequest {
    private Integer confirmedQty;
    private String operator;

    public CompleteReplenishTaskRequest() {}

    public Integer getConfirmedQty() { return confirmedQty; }
    public void setConfirmedQty(Integer confirmedQty) { this.confirmedQty = confirmedQty; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
}
