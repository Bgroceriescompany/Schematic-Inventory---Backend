package com.bgroceries.mapping.dto;

public class GenerateStructureRequest {
    private String area; // STORE or STOCK_ROOM
    private int zones;
    private int tables;
    private int floors;
    private int blocks;

    public GenerateStructureRequest() {}

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getZones() { return zones; }
    public void setZones(int zones) { this.zones = zones; }

    public int getTables() { return tables; }
    public void setTables(int tables) { this.tables = tables; }

    public int getFloors() { return floors; }
    public void setFloors(int floors) { this.floors = floors; }

    public int getBlocks() { return blocks; }
    public void setBlocks(int blocks) { this.blocks = blocks; }
}
