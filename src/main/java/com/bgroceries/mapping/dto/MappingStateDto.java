package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.*;

import java.util.List;

public class MappingStateDto {
    private List<Zone> zones;
    private List<StoreTable> tables;
    private List<Floor> floors;
    private List<Block> blocks;
    private List<Product> products;
    private List<SlotMapping> mappings;
    private List<LocationCode> locationCodes;

    public MappingStateDto() {}

    public MappingStateDto(List<Zone> zones,
                           List<StoreTable> tables,
                           List<Floor> floors,
                           List<Block> blocks,
                           List<Product> products,
                           List<SlotMapping> mappings,
                           List<LocationCode> locationCodes) {
        this.zones = zones;
        this.tables = tables;
        this.floors = floors;
        this.blocks = blocks;
        this.products = products;
        this.mappings = mappings;
        this.locationCodes = locationCodes;
    }

    public MappingStateDto(List<Zone> zones,
                           List<StoreTable> tables,
                           List<Floor> floors,
                           List<Block> blocks,
                           List<Product> products,
                           List<SlotMapping> mappings) {
        this(zones, tables, floors, blocks, products, mappings, null);
    }

    public List<Zone> getZones() { return zones; }
    public void setZones(List<Zone> zones) { this.zones = zones; }

    public List<StoreTable> getTables() { return tables; }
    public void setTables(List<StoreTable> tables) { this.tables = tables; }

    public List<Floor> getFloors() { return floors; }
    public void setFloors(List<Floor> floors) { this.floors = floors; }

    public List<Block> getBlocks() { return blocks; }
    public void setBlocks(List<Block> blocks) { this.blocks = blocks; }

    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }

    public List<SlotMapping> getMappings() { return mappings; }
    public void setMappings(List<SlotMapping> mappings) { this.mappings = mappings; }

    public List<LocationCode> getLocationCodes() { return locationCodes; }
    public void setLocationCodes(List<LocationCode> locationCodes) { this.locationCodes = locationCodes; }
}
