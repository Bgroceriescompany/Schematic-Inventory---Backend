package com.bgroceries.mapping.dto;

public class CreateCycleCountRequest {
    private String zoneCode; // Optional zone filter (e.g. GRC, DND, etc.)
    private String area; // Optional STORE or STOCK_ROOM
    private String createdBy = "Store Staff";
    private String notes;

    public CreateCycleCountRequest() {}

    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
