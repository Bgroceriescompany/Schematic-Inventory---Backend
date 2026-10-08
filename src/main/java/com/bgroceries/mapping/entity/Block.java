package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "blocks")
public class Block {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "floor_id", nullable = false, length = 64)
    private String floorId;

    @Column(nullable = false)
    private int number;

    @Column(name = "code", length = 100)
    private String code;

    @Column(name = "location_code", length = 100)
    private String locationCode;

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

    @Column(name = "product_id", length = 64)
    private String productId;

    public Block() {}

    public Block(String id, String floorId, int number, String code, String locationCode,
                 String cell, String position, String categoryDesc, String categoryEn, String categoryKm,
                 String productId) {
        this.id = id;
        this.floorId = floorId;
        this.number = number;
        this.code = code;
        this.locationCode = locationCode != null ? locationCode : code;
        this.cell = cell;
        this.position = position;
        this.categoryDesc = categoryDesc;
        this.categoryEn = categoryEn;
        this.categoryKm = categoryKm;
        this.productId = productId;
    }

    public Block(String id, String floorId, int number, String code, String productId) {
        this(id, floorId, number, code, code, null, null, null, null, null, productId);
    }

    public Block(String id, String floorId, int number, String productId) {
        this(id, floorId, number, null, null, null, null, null, null, null, productId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFloorId() { return floorId; }
    public void setFloorId(String floorId) { this.floorId = floorId; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getCode() { return code; }
    public void setCode(String code) {
        this.code = code;
        if (this.locationCode == null) this.locationCode = code;
    }

    public String getLocationCode() { return locationCode != null ? locationCode : code; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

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

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
}
