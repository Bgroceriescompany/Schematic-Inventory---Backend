package com.bgroceries.mapping.dto;

import java.util.Map;

public class RecordCountRequest {
    // Map of lineId -> countedQty
    private Map<String, Integer> counts;
    private String notes;

    public RecordCountRequest() {}

    public Map<String, Integer> getCounts() { return counts; }
    public void setCounts(Map<String, Integer> counts) { this.counts = counts; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
