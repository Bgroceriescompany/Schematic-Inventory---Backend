package com.bgroceries.mapping.dto;

import java.util.List;

public class GenerateLocationsRequest {
    private String fixtureId;
    private String zoneCode;
    private Integer bayCount;
    private Integer startBay = 1;
    private List<String> faces; // e.g. ["A", "B"] or ["A"] or ["A", "B", "C"]
    private List<String> levels; // e.g. ["A", "B", "C", "D", "E"]
    private Integer positionsPerShelf = 1;
    private String storePrefix = "BG01";

    public GenerateLocationsRequest() {}

    public String getFixtureId() { return fixtureId; }
    public void setFixtureId(String fixtureId) { this.fixtureId = fixtureId; }

    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }

    public Integer getBayCount() { return bayCount; }
    public void setBayCount(Integer bayCount) { this.bayCount = bayCount; }

    public Integer getStartBay() { return startBay; }
    public void setStartBay(Integer startBay) { this.startBay = startBay; }

    public List<String> getFaces() { return faces; }
    public void setFaces(List<String> faces) { this.faces = faces; }

    public List<String> getLevels() { return levels; }
    public void setLevels(List<String> levels) { this.levels = levels; }

    public Integer getPositionsPerShelf() { return positionsPerShelf; }
    public void setPositionsPerShelf(Integer positionsPerShelf) { this.positionsPerShelf = positionsPerShelf; }

    public String getStorePrefix() { return storePrefix; }
    public void setStorePrefix(String storePrefix) { this.storePrefix = storePrefix; }
}
