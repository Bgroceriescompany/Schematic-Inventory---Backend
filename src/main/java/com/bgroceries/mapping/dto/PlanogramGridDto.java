package com.bgroceries.mapping.dto;

import java.util.List;
import java.util.Map;

public class PlanogramGridDto {
    private String zone;
    private String aisle;
    private List<String> bays;
    private List<String> levels;
    private Map<String, List<PlanogramAssignmentDto>> slots; // key: bay_level e.g. "01_02"
    private Map<String, Integer> shelfStockMap; // key: locationId -> stockQty

    public PlanogramGridDto() {}

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getAisle() { return aisle; }
    public void setAisle(String aisle) { this.aisle = aisle; }

    public List<String> getBays() { return bays; }
    public void setBays(List<String> bays) { this.bays = bays; }

    public List<String> getLevels() { return levels; }
    public void setLevels(List<String> levels) { this.levels = levels; }

    public Map<String, List<PlanogramAssignmentDto>> getSlots() { return slots; }
    public void setSlots(Map<String, List<PlanogramAssignmentDto>> slots) { this.slots = slots; }

    public Map<String, Integer> getShelfStockMap() { return shelfStockMap; }
    public void setShelfStockMap(Map<String, Integer> shelfStockMap) { this.shelfStockMap = shelfStockMap; }
}
