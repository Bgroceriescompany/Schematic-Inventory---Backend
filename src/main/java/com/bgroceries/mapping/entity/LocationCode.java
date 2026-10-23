package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@com.fasterxml.jackson.annotation.JsonTypeInfo(
    use = com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME,
    include = com.fasterxml.jackson.annotation.JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "area", visible = true, defaultImpl = MainStoreLocationCode.class)
@com.fasterxml.jackson.annotation.JsonSubTypes({
    @com.fasterxml.jackson.annotation.JsonSubTypes.Type(value = MainStoreLocationCode.class, name = "STORE"),
    @com.fasterxml.jackson.annotation.JsonSubTypes.Type(value = StockRoomLocationCode.class, name = "STOCK_ROOM"),
    @com.fasterxml.jackson.annotation.JsonSubTypes.Type(value = WarehouseLocationCode.class, name = "WAREHOUSE")
})
public abstract class LocationCode {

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

    public static final String AREA_WAREHOUSE = "WAREHOUSE";
    public static final String TYPE_WAREHOUSE = "WAREHOUSE";

    public static final String AREA_MAIN_STORE = "STORE";
    public static final String AREA_STOCK_ROOM = "STOCK_ROOM";

    public static final String TYPE_MAIN_STORE = "MAIN_STORE";
    public static final String TYPE_STOCK_ROOM = "STOCK_ROOM";

    @Column(name = "area", length = 50)
    private String area = AREA_MAIN_STORE;

    @Column(name = "location_type", length = 50)
    private String locationType = TYPE_MAIN_STORE;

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

    @Column(name = "linked_warehouse", columnDefinition = "TEXT")
    private String linkedWarehouse;

    public String getLinkedWarehouse() { return linkedWarehouse; }
    public void setLinkedWarehouse(String linkedWarehouse) { this.linkedWarehouse = linkedWarehouse; }

    @Transient
    public java.util.List<String> getLinkedWarehouseLocations() {
        if (linkedWarehouse == null || linkedWarehouse.isBlank()) return java.util.Collections.emptyList();
        return java.util.Arrays.stream(linkedWarehouse.split(","))
                .map(String::trim).filter(code -> !code.isEmpty()).distinct().toList();
    }
    public void setLinkedWarehouseLocations(java.util.List<String> locations) {
        this.linkedWarehouse = locations == null ? "" : locations.stream()
                .filter(java.util.Objects::nonNull).map(String::trim)
                .filter(code -> !code.isEmpty()).distinct().collect(java.util.stream.Collectors.joining(", "));
    }

    @Column(name = "main_store_location_code", columnDefinition = "TEXT")
    private String mainStoreLocationCode;

    @Column(name = "stock_room_location_code", columnDefinition = "TEXT")
    private String stockRoomLocationCode;

    @Column(name = "temperature_class", length = 50)
    private String temperatureClass = "AMBIENT";

    @Column(name = "canonical_code", length = 150)
    private String canonicalCode;

    @Column(name = "fixture_id", length = 64)
    private String fixtureId;

    @Column(name = "face", length = 20)
    private String face = "A";

    @Column(name = "staff_guide_name", length = 255)
    private String staffGuideName;

    @Column(name = "walking_sequence")
    private Integer walkingSequence = 0;

    protected LocationCode() {}

    public static LocationCode create() { return create(AREA_MAIN_STORE); }

    public static LocationCode create(String area) {
        String normalized = normalizeArea(area);
        if (AREA_WAREHOUSE.equals(normalized)) return new WarehouseLocationCode();
        if (AREA_STOCK_ROOM.equals(normalized)) return new StockRoomLocationCode();
        return new MainStoreLocationCode();
    }

    public static String normalizeArea(String area) {
        String value = area == null ? "" : area.trim().toUpperCase(java.util.Locale.ROOT);
        return switch (value) {
            case "WAREHOUSE" -> AREA_WAREHOUSE;
            case "STOCK_ROOM", "STOCK ROOM", "STOCKROOM" -> AREA_STOCK_ROOM;
            default -> AREA_MAIN_STORE;
        };
    }

    /** Route all create/update/import paths to the correct physical table. */
    public static LocationCode forStorage(LocationCode source) {
        LocationCode target = create(source.getArea());
        // Copy stored fields directly: alias getters/setters may replace codes or links.
        try {
            for (java.lang.reflect.Field field : LocationCode.class.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.set(target, field.get(source));
                }
            }
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("Cannot copy location data", ex);
        }
        target.setArea(normalizeArea(source.getArea()));
        if (AREA_STOCK_ROOM.equals(target.getArea()) && "STAGING".equals(source.locationType)) target.locationType = "STAGING";
        return target;
    }

    public static LocationCode create(String id, String code, String fullCode, String store, String storeName,
                        String zone, String zoneName, String zoneNameKm,
                        String aisle, String round, String side,
                        String bay, String block, String shelf, String cell,
                        String position, String categoryDesc, String categoryEn, String categoryKm,
                        String barcode, String remark, String area, String status,
                        String blockId, String productId) {
        LocationCode loc = create(area);
        loc.id = id;
        loc.code = code != null ? code : fullCode;
        loc.fullCode = fullCode != null ? fullCode : code;
        loc.store = store != null ? store : "BG01";
        loc.storeName = storeName;
        loc.zone = zone;
        loc.zoneName = zoneName;
        loc.zoneNameKm = zoneNameKm;
        loc.aisle = aisle != null ? aisle : round;
        loc.round = round != null ? round : aisle;
        loc.side = side;
        loc.bay = bay != null ? bay : block;
        loc.block = block != null ? block : bay;
        loc.shelf = shelf != null ? shelf : cell;
        loc.cell = cell != null ? cell : shelf;
        loc.position = position;
        loc.categoryDesc = categoryDesc;
        loc.categoryEn = categoryEn;
        loc.categoryKm = categoryKm;
        loc.barcode = barcode != null ? barcode : loc.code;
        loc.remark = remark;
        loc.setArea(area);
        loc.status = status != null ? status : "ACTIVE";
        loc.blockId = blockId;
        loc.productId = productId;
        return loc;
    }

    public String getTemperatureClass() { return temperatureClass != null ? temperatureClass : "AMBIENT"; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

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

    public String getArea() { return area != null ? area : AREA_MAIN_STORE; }
    public void setArea(String area) {
        if (area != null) {
            String u = area.trim().toUpperCase();
            if (u.equals("MAIN_STORE") || u.equals("MAIN STORE") || u.equals("STORE") || u.equals("FLOOR")) {
                this.area = AREA_MAIN_STORE;
                this.locationType = TYPE_MAIN_STORE;
            } else if (u.equals("STOCK_ROOM") || u.equals("STOCK ROOM") || u.equals("STOCKROOM")) {
                this.area = AREA_STOCK_ROOM;
                this.locationType = TYPE_STOCK_ROOM;
            } else if (u.equals("WAREHOUSE")) {
                this.area = AREA_WAREHOUSE;
                this.locationType = TYPE_WAREHOUSE;
            } else {
                this.area = u;
                this.locationType = isStockRoom() ? TYPE_STOCK_ROOM : TYPE_MAIN_STORE;
            }
        } else {
            this.area = AREA_MAIN_STORE;
            this.locationType = TYPE_MAIN_STORE;
        }
    }

    public String getLocationType() {
        if (locationType != null && !locationType.isBlank()) {
            return locationType;
        }
        return AREA_WAREHOUSE.equalsIgnoreCase(area) ? TYPE_WAREHOUSE : isStockRoom() ? TYPE_STOCK_ROOM : TYPE_MAIN_STORE;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
        if (locationType != null) {
            String u = locationType.trim().toUpperCase();
            if (u.equals("WAREHOUSE")) {
                this.area = AREA_WAREHOUSE;
            } else if (u.contains("STOCK")) {
                this.area = AREA_STOCK_ROOM;
            } else if (u.contains("STORE") || u.contains("MAIN")) {
                this.area = AREA_MAIN_STORE;
            }
        }
    }

    public boolean isMainStore() {
        return AREA_MAIN_STORE.equals(normalizeArea(area));
    }

    public boolean isStockRoom() {
        return AREA_STOCK_ROOM.equals(normalizeArea(area));
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBlockId() { return blockId; }
    public void setBlockId(String blockId) { this.blockId = blockId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getMainStoreLocationCode() {
        if (mainStoreLocationCode != null && !mainStoreLocationCode.isBlank()) {
            return mainStoreLocationCode;
        }
        if (isMainStore()) {
            return getCode();
        }
        return linkedStoreLocation;
    }

    public void setMainStoreLocationCode(String mainStoreLocationCode) {
        this.mainStoreLocationCode = mainStoreLocationCode;
        if (isMainStore()) {
            if (this.code == null || this.code.isBlank()) {
                this.code = mainStoreLocationCode;
            }
            if (this.fullCode == null || this.fullCode.isBlank()) {
                this.fullCode = mainStoreLocationCode;
            }
        } else {
            this.linkedStoreLocation = mainStoreLocationCode;
        }
    }

    public String getStockRoomLocationCode() {
        if (stockRoomLocationCode != null && !stockRoomLocationCode.isBlank()) {
            return stockRoomLocationCode;
        }
        if (isStockRoom()) {
            return getCode();
        }
        return linkedStockRoom;
    }

    public void setStockRoomLocationCode(String stockRoomLocationCode) {
        this.stockRoomLocationCode = stockRoomLocationCode;
        if (isStockRoom()) {
            if (this.code == null || this.code.isBlank()) {
                this.code = stockRoomLocationCode;
            }
            if (this.fullCode == null || this.fullCode.isBlank()) {
                this.fullCode = stockRoomLocationCode;
            }
        } else {
            this.linkedStockRoom = stockRoomLocationCode;
        }
    }

    public String getLinkedStoreLocation() {
        if (linkedStoreLocation != null && !linkedStoreLocation.isBlank()) {
            return linkedStoreLocation;
        }
        return isMainStore() ? getCode() : mainStoreLocationCode;
    }

    public void setLinkedStoreLocation(String linkedStoreLocation) {
        this.linkedStoreLocation = linkedStoreLocation;
        if (this.mainStoreLocationCode == null || this.mainStoreLocationCode.isBlank()) {
            this.mainStoreLocationCode = linkedStoreLocation;
        }
    }

    public String getLinkedStockRoom() {
        if (linkedStockRoom != null && !linkedStockRoom.isBlank()) {
            return linkedStockRoom;
        }
        return isStockRoom() ? getCode() : stockRoomLocationCode;
    }

    public void setLinkedStockRoom(String linkedStockRoom) {
        this.linkedStockRoom = linkedStockRoom;
        if (this.stockRoomLocationCode == null || this.stockRoomLocationCode.isBlank()) {
            this.stockRoomLocationCode = linkedStockRoom;
        }
    }

    @Transient
    public String getMainStoreLocation() {
        return getMainStoreLocationCode();
    }
    public void setMainStoreLocation(String mainStoreLocation) {
        setMainStoreLocationCode(mainStoreLocation);
    }

    @Transient
    public String getStockRoomLocation() {
        return getStockRoomLocationCode();
    }
    public void setStockRoomLocation(String stockRoomLocation) {
        setStockRoomLocationCode(stockRoomLocation);
    }

    @Transient
    public String getStoreLocationCode() {
        return getMainStoreLocationCode();
    }
    public void setStoreLocationCode(String storeLocationCode) {
        setMainStoreLocationCode(storeLocationCode);
    }

    @Transient
    public String getStockLocationCode() {
        return getStockRoomLocationCode();
    }
    public void setStockLocationCode(String stockLocationCode) {
        setStockRoomLocationCode(stockLocationCode);
    }

    public String getCanonicalCode() { return canonicalCode; }
    public void setCanonicalCode(String canonicalCode) { this.canonicalCode = canonicalCode; }

    public String getFixtureId() { return fixtureId; }
    public void setFixtureId(String fixtureId) { this.fixtureId = fixtureId; }

    public String getFace() { return face; }
    public void setFace(String face) { this.face = face; }

    public String getStaffGuideName() { return staffGuideName; }
    public void setStaffGuideName(String staffGuideName) { this.staffGuideName = staffGuideName; }

    public Integer getWalkingSequence() { return walkingSequence != null ? walkingSequence : 0; }
    public void setWalkingSequence(Integer walkingSequence) { this.walkingSequence = walkingSequence; }
}
