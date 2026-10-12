package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "location_codes", indexes = {
    @Index(name = "idx_loc_code", columnList = "code"),
    @Index(name = "idx_loc_full_code", columnList = "full_code"),
    @Index(name = "idx_loc_barcode", columnList = "barcode"),
    @Index(name = "idx_loc_zone", columnList = "zone"),
    @Index(name = "idx_loc_area", columnList = "area")
})
public class LocationCode {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "full_code", length = 100)
    private String fullCode;

    @Column(name = "store", length = 50)
    private String store;

    @Column(name = "store_name", length = 255)
    private String storeName;

    @Column(name = "zone", length = 50)
    private String zone;

    @Column(name = "zone_name", length = 255)
    private String zoneName;

    @Column(name = "zone_name_km", length = 255)
    private String zoneNameKm;

    @Column(name = "aisle", length = 50)
    private String aisle;

    @Column(name = "round", length = 50)
    private String round;

    @Column(name = "side", length = 20)
    private String side;

    @Column(name = "bay", length = 50)
    private String bay;

    @Column(name = "block", length = 50)
    private String block;

    @Column(name = "shelf", length = 50)
    private String shelf;

    @Column(name = "cell", length = 50)
    private String cell;

    @Column(name = "position", length = 50)
    private String position;

    @Column(name = "category_desc", length = 255)
    private String categoryDesc;

    @Column(name = "category_en", length = 255)
    private String categoryEn;

    @Column(name = "category_km", length = 255)
    private String categoryKm;

    @Column(name = "barcode", length = 100)
    private String barcode;

    @Column(name = "remark", length = 255)
    private String remark;

    @Column(name = "area", length = 50)
    private String area = "STORE";

    @Column(name = "status", length = 50)
    private String status = "ACTIVE";

    @Column(name = "block_id", length = 64)
    private String blockId;

    @Column(name = "product_id", length = 64)
    private String productId;

    @Column(name = "linked_store_location", columnDefinition = "TEXT")
    private String linkedStoreLocation;

    @Column(name = "linked_stock_room", columnDefinition = "TEXT")
    private String linkedStockRoom;

    public LocationCode() {}

    public LocationCode(String id, String code, String fullCode, String store, String storeName,
                        String zone, String zoneName, String zoneNameKm,
                        String aisle, String round, String side,
                        String bay, String block, String shelf, String cell,
                        String position, String categoryDesc, String categoryEn, String categoryKm,
                        String barcode, String remark, String area, String status,
                        String blockId, String productId) {
        this.id = id;
        this.code = code != null ? code : fullCode;
        this.fullCode = fullCode != null ? fullCode : code;
        this.store = store != null ? store : "BG01";
        this.storeName = storeName;
        this.zone = zone;
        this.zoneName = zoneName;
        this.zoneNameKm = zoneNameKm;
        this.aisle = aisle != null ? aisle : round;
        this.round = round != null ? round : aisle;
        this.side = side;
        this.bay = bay != null ? bay : block;
        this.block = block != null ? block : bay;
        this.shelf = shelf != null ? shelf : cell;
        this.cell = cell != null ? cell : shelf;
        this.position = position;
        this.categoryDesc = categoryDesc;
        this.categoryEn = categoryEn;
        this.categoryKm = categoryKm;
        this.barcode = barcode != null ? barcode : this.code;
        this.remark = remark;
        this.area = area != null ? area : "STORE";
        this.status = status != null ? status : "ACTIVE";
        this.blockId = blockId;
        this.productId = productId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code != null ? code : fullCode; }
    public void setCode(String code) {
        this.code = code;
        if (this.fullCode == null) this.fullCode = code;
    }

    public String getFullCode() { return fullCode != null ? fullCode : code; }
    public void setFullCode(String fullCode) {
        this.fullCode = fullCode;
        if (this.code == null) this.code = fullCode;
    }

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

    public String getAisle() { return aisle != null ? aisle : round; }
    public void setAisle(String aisle) {
        this.aisle = aisle;
        if (this.round == null) this.round = aisle;
    }

    public String getRound() { return round != null ? round : aisle; }
    public void setRound(String round) {
        this.round = round;
        if (this.aisle == null) this.aisle = round;
    }

    public String getSide() { return side; }
    public void setSide(String side) { this.side = side; }

    public String getBay() { return bay != null ? bay : block; }
    public void setBay(String bay) {
        this.bay = bay;
        if (this.block == null) this.block = bay;
    }

    public String getBlock() { return block != null ? block : bay; }
    public void setBlock(String block) {
        this.block = block;
        if (this.bay == null) this.bay = block;
    }

    public String getShelf() { return shelf != null ? shelf : cell; }
    public void setShelf(String shelf) {
        this.shelf = shelf;
        if (this.cell == null) this.cell = shelf;
    }

    public String getCell() { return cell != null ? cell : shelf; }
    public void setCell(String cell) {
        this.cell = cell;
        if (this.shelf == null) this.shelf = cell;
    }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getCategoryDesc() { return categoryDesc; }
    public void setCategoryDesc(String categoryDesc) { this.categoryDesc = categoryDesc; }

    public String getCategoryEn() { return categoryEn; }
    public void setCategoryEn(String categoryEn) { this.categoryEn = categoryEn; }

    public String getCategoryKm() { return categoryKm; }
    public void setCategoryKm(String categoryKm) { this.categoryKm = categoryKm; }

    public String getBarcode() { return barcode != null ? barcode : code; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBlockId() { return blockId; }
    public void setBlockId(String blockId) { this.blockId = blockId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getLinkedStoreLocation() { return linkedStoreLocation; }
    public void setLinkedStoreLocation(String linkedStoreLocation) { this.linkedStoreLocation = linkedStoreLocation; }

    public String getLinkedStockRoom() { return linkedStockRoom; }
    public void setLinkedStockRoom(String linkedStockRoom) { this.linkedStockRoom = linkedStockRoom; }

    @Transient
    public String getStockRoomLocation() { return linkedStockRoom; }
    public void setStockRoomLocation(String stockRoomLocation) {
        if (stockRoomLocation != null && !stockRoomLocation.isBlank()) {
            this.linkedStockRoom = stockRoomLocation;
        }
    }
}
