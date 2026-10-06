package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "slot_mappings")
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

    public SlotMapping() {}

    public SlotMapping(String id, String code, String storeBlockId, String stockBlockId, String productId) {
        this.id = id;
        this.code = code;
        this.storeBlockId = storeBlockId;
        this.stockBlockId = stockBlockId;
        this.productId = productId;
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
}
