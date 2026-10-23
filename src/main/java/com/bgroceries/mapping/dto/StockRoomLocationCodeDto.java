package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.LocationCode;

public class StockRoomLocationCodeDto {
    private String id;
    private String code;
    private String fullCode;
    private String stockRoomLocationCode;
    private String mainStoreLocationCode;
    private String store;
    private String storeName;
    private String zone;
    private String zoneName;
    private String zoneNameKm;
    private String aisle;
    private String round;
    private String side;
    private String bay;
    private String block;
    private String shelf;
    private String cell;
    private String position;
    private String categoryDesc;
    private String categoryEn;
    private String categoryKm;
    private String barcode;
    private String remark;
    private String area = "STOCK_ROOM";
    private String locationType = "STOCK_ROOM";
    private String status = "ACTIVE";
    private String blockId;
    private String productId;
    private String linkedStoreLocation;
    private String linkedWarehouse;

    public String getLinkedWarehouse() { return linkedWarehouse; }
    public void setLinkedWarehouse(String linkedWarehouse) { this.linkedWarehouse = linkedWarehouse; }
    public java.util.List<String> getLinkedWarehouseLocations() {
        return linkedWarehouse == null || linkedWarehouse.isBlank() ? java.util.Collections.emptyList()
                : java.util.Arrays.stream(linkedWarehouse.split(",")).map(String::trim).filter(code -> !code.isBlank()).distinct().toList();
    }
    public void setLinkedWarehouseLocations(java.util.List<String> locations) {
        linkedWarehouse = locations == null ? "" : String.join(", ", locations);
    }

    public StockRoomLocationCodeDto() {}

    public static StockRoomLocationCodeDto fromEntity(LocationCode loc) {
        if (loc == null) return null;
        StockRoomLocationCodeDto dto = new StockRoomLocationCodeDto();
        dto.setId(loc.getId());
        dto.setCode(loc.getCode());
        dto.setFullCode(loc.getFullCode());
        dto.setStockRoomLocationCode(loc.getStockRoomLocationCode());
        dto.setMainStoreLocationCode(loc.getMainStoreLocationCode());
        dto.setStore(loc.getStore());
        dto.setStoreName(loc.getStoreName());
        dto.setZone(loc.getZone());
        dto.setZoneName(loc.getZoneName());
        dto.setZoneNameKm(loc.getZoneNameKm());
        dto.setAisle(loc.getAisle());
        dto.setRound(loc.getRound());
        dto.setSide(loc.getSide());
        dto.setBay(loc.getBay());
        dto.setBlock(loc.getBlock());
        dto.setShelf(loc.getShelf());
        dto.setCell(loc.getCell());
        dto.setPosition(loc.getPosition());
        dto.setCategoryDesc(loc.getCategoryDesc());
        dto.setCategoryEn(loc.getCategoryEn());
        dto.setCategoryKm(loc.getCategoryKm());
        dto.setBarcode(loc.getBarcode());
        dto.setRemark(loc.getRemark());
        dto.setArea("STOCK_ROOM");
        dto.setLocationType("STOCK_ROOM");
        dto.setStatus(loc.getStatus());
        dto.setBlockId(loc.getBlockId());
        dto.setProductId(loc.getProductId());
        dto.setLinkedStoreLocation(loc.getMainStoreLocationCode());
        dto.setLinkedWarehouse(loc.getLinkedWarehouse());
        return dto;
    }

    public LocationCode toEntity() {
        LocationCode loc = LocationCode.create("STOCK_ROOM");
        loc.setId(this.id);
        loc.setCode(this.code != null ? this.code : this.stockRoomLocationCode);
        loc.setFullCode(this.fullCode != null ? this.fullCode : this.code);
        loc.setStockRoomLocationCode(loc.getCode());
        loc.setMainStoreLocationCode(this.mainStoreLocationCode != null ? this.mainStoreLocationCode : this.linkedStoreLocation);
        loc.setStore(this.store != null ? this.store : "BG01");
        loc.setStoreName(this.storeName);
        loc.setZone(this.zone);
        loc.setZoneName(this.zoneName);
        loc.setZoneNameKm(this.zoneNameKm);
        loc.setAisle(this.aisle);
        loc.setRound(this.round);
        loc.setSide(this.side);
        loc.setBay(this.bay);
        loc.setBlock(this.block);
        loc.setShelf(this.shelf);
        loc.setCell(this.cell);
        loc.setPosition(this.position);
        loc.setCategoryDesc(this.categoryDesc);
        loc.setCategoryEn(this.categoryEn);
        loc.setCategoryKm(this.categoryKm);
        loc.setBarcode(this.barcode != null ? this.barcode : loc.getCode());
        loc.setRemark(this.remark);
        loc.setArea("STOCK_ROOM");
        loc.setLocationType("STOCK_ROOM");
        loc.setStatus(this.status != null ? this.status : "ACTIVE");
        loc.setBlockId(this.blockId);
        loc.setProductId(this.productId);
        loc.setLinkedStoreLocation(this.mainStoreLocationCode != null ? this.mainStoreLocationCode : this.linkedStoreLocation);
        loc.setLinkedWarehouse(this.linkedWarehouse);
        return loc;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getFullCode() { return fullCode; }
    public void setFullCode(String fullCode) { this.fullCode = fullCode; }

    public String getStockRoomLocationCode() { return stockRoomLocationCode != null ? stockRoomLocationCode : code; }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    public String getMainStoreLocationCode() { return mainStoreLocationCode != null ? mainStoreLocationCode : linkedStoreLocation; }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStore() { return store; }
    public void setStore(String store) { this.store = store; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getZoneNameKm() { return zoneNameKm; }
    public void setZoneNameKm(String zoneNameKm) { this.zoneNameKm = zoneNameKm; }

    public String getAisle() { return aisle; }
    public void setAisle(String aisle) { this.aisle = aisle; }

    public String getRound() { return round; }
    public void setRound(String round) { this.round = round; }

    public String getSide() { return side; }
    public void setSide(String side) { this.side = side; }

    public String getBay() { return bay; }
    public void setBay(String bay) { this.bay = bay; }

    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }

    public String getShelf() { return shelf; }
    public void setShelf(String shelf) { this.shelf = shelf; }

    public String getCell() { return cell; }
    public void setCell(String cell) { this.cell = cell; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getCategoryDesc() { return categoryDesc; }
    public void setCategoryDesc(String categoryDesc) { this.categoryDesc = categoryDesc; }

    public String getCategoryEn() { return categoryEn; }
    public void setCategoryEn(String categoryEn) { this.categoryEn = categoryEn; }

    public String getCategoryKm() { return categoryKm; }
    public void setCategoryKm(String categoryKm) { this.categoryKm = categoryKm; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getLocationType() { return locationType; }
    public void setLocationType(String locationType) { this.locationType = locationType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBlockId() { return blockId; }
    public void setBlockId(String blockId) { this.blockId = blockId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getLinkedStoreLocation() { return linkedStoreLocation; }
    public void setLinkedStoreLocation(String linkedStoreLocation) { this.linkedStoreLocation = linkedStoreLocation; }
}
