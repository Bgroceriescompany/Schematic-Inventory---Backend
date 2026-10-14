package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "slot_mappings", indexes = {
    @Index(name = "idx_mapping_code", columnList = "code"),
    @Index(name = "idx_mapping_store_block", columnList = "store_block_id"),
    @Index(name = "idx_mapping_stock_block", columnList = "stock_block_id"),
    @Index(name = "idx_mapping_product", columnList = "product_id"),
    @Index(name = "idx_mapping_main_store_loc", columnList = "main_store_location_code"),
    @Index(name = "idx_mapping_stock_room_loc", columnList = "stock_room_location_code")
})
public class SlotMapping {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, unique = true, length = 20)
    private String code; // MS-01, MS-02

    @Column(name = "store_block_id", nullable = false, unique = true, length = 64)
    private String storeBlockId;

    @Column(name = "stock_block_id", nullable = false, unique = true, length = 64)
    private String stockBlockId;

    @Column(name = "product_id", nullable = false, length = 64)
    private String productId;

    @Column(name = "main_store_location_code", length = 100)
    private String mainStoreLocationCode;

    @Column(name = "stock_room_location_code", length = 100)
    private String stockRoomLocationCode;

    public SlotMapping() {}

    public SlotMapping(String id, String code, String storeBlockId, String stockBlockId, String productId) {
        this.id = id;
        this.code = code;
        this.storeBlockId = storeBlockId;
        this.stockBlockId = stockBlockId;
        this.productId = productId;
    }

    public SlotMapping(String id, String code, String storeBlockId, String stockBlockId, String productId,
                       String mainStoreLocationCode, String stockRoomLocationCode) {
        this.id = id;
        this.code = code;
        this.storeBlockId = storeBlockId;
        this.stockBlockId = stockBlockId;
        this.productId = productId;
        this.mainStoreLocationCode = mainStoreLocationCode;
        this.stockRoomLocationCode = stockRoomLocationCode;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getStoreBlockId() { return storeBlockId; }
    public void setStoreBlockId(String storeBlockId) { this.storeBlockId = storeBlockId; }

    public String getStockBlockId() { return stockBlockId; }
    public void setStockBlockId(String stockBlockId) { this.stockBlockId = stockBlockId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getMainStoreLocationCode() { return mainStoreLocationCode; }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStockRoomLocationCode() { return stockRoomLocationCode; }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    public String getStoreLocationCode() { return mainStoreLocationCode; }
    public void setStoreLocationCode(String s) { this.mainStoreLocationCode = s; }

    public String getStockLocationCode() { return stockRoomLocationCode; }
    public void setStockLocationCode(String s) { this.stockRoomLocationCode = s; }

    public String getMainStoreLocation() { return mainStoreLocationCode; }
    public void setMainStoreLocation(String s) { this.mainStoreLocationCode = s; }

    public String getStockRoomLocation() { return stockRoomLocationCode; }
    public void setStockRoomLocation(String s) { this.stockRoomLocationCode = s; }

    public String getLinkedStoreLocation() { return mainStoreLocationCode; }
    public void setLinkedStoreLocation(String s) { this.mainStoreLocationCode = s; }

    public String getLinkedStockRoom() { return stockRoomLocationCode; }
    public void setLinkedStockRoom(String s) { this.stockRoomLocationCode = s; }
}
