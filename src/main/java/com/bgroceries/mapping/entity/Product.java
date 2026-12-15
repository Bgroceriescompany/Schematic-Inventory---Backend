package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_prod_sku", columnList = "sku"),
    @Index(name = "idx_prod_barcode", columnList = "barcode"),
    @Index(name = "idx_prod_main_store_loc", columnList = "main_store_location_code"),
    @Index(name = "idx_prod_stock_room_loc", columnList = "stock_room_location_code")
})
public class Product {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_km", nullable = false)
    private String nameKm;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "category_desc", length = 255)
    private String categoryDesc;

    @Column(name = "barcode", length = 100)
    private String barcode;

    @Column(name = "price")
    private Double price;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "stock_qty")
    private Integer stockQty;

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(name = "catalog_fields", columnDefinition = "jsonb")
    private java.util.Map<String, Object> catalogFields;

    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public java.util.Map<String, Object> catalogFields() {
        return catalogFields == null ? java.util.Map.of() : catalogFields;
    }

    public void updateCatalogFields(java.util.Map<String, Object> fields) {
        if (fields.isEmpty()) return;
        if (catalogFields == null) catalogFields = new java.util.LinkedHashMap<>();
        catalogFields.putAll(fields);
    }

    @Column(name = "image", columnDefinition = "TEXT")
    private String image;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "main_store_location_code", length = 100)
    private String mainStoreLocationCode;

    @Column(name = "stock_room_location_code", length = 100)
    private String stockRoomLocationCode;

    @Column(name = "temperature_class", length = 50)
    private String temperatureClass = "AMBIENT";

    public Product() {}

    public Product(String id, String sku, String nameEn, String nameKm) {
        this.id = id;
        this.sku = sku;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
        this.status = "ACTIVE";
    }

    public Product(String id, String sku, String nameEn, String nameKm, String category, String categoryDesc) {
        this.id = id;
        this.sku = sku;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
        this.category = category;
        this.categoryDesc = categoryDesc;
        this.status = "ACTIVE";
    }

    public Product(String id, String sku, String nameEn, String nameKm, String category,
                   String categoryDesc, String barcode, Double price, String unit,
                   Integer stockQty, String image, String status) {
        this.id = id;
        this.sku = sku;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
        this.category = category;
        this.categoryDesc = categoryDesc;
        this.barcode = barcode;
        this.price = price;
        this.unit = unit;
        this.stockQty = stockQty;
        this.image = image;
        this.status = status != null ? status : "ACTIVE";
    }

    public Product(String id, String sku, String nameEn, String nameKm, String category,
                   String categoryDesc, String barcode, Double price, String unit,
                   Integer stockQty, String image, String status,
                   String mainStoreLocationCode, String stockRoomLocationCode) {
        this(id, sku, nameEn, nameKm, category, categoryDesc, barcode, price, unit, stockQty, image, status);
        this.mainStoreLocationCode = mainStoreLocationCode;
        this.stockRoomLocationCode = stockRoomLocationCode;
    }

    public String getTemperatureClass() { return temperatureClass != null ? temperatureClass : "AMBIENT"; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCategoryDesc() { return categoryDesc; }
    public void setCategoryDesc(String categoryDesc) { this.categoryDesc = categoryDesc; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Integer getStockQty() { return stockQty; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMainStoreLocationCode() { return mainStoreLocationCode; }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStockRoomLocationCode() { return stockRoomLocationCode; }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    // Frontend compatibility getters & aliases
    public String getCode() { return sku; }
    public String getName() { return nameEn; }
    public String getNameKh() { return nameKm; }
    public String getBarCode() { return barcode; }
    public Double getBasePrice() { return price; }
    public String getUom() { return unit; }
    public Integer getOnHand() { return stockQty; }
    public Integer getStock() { return stockQty; }
    public String getImageUrl() { return image; }

    public String getMainStoreLocation() { return mainStoreLocationCode; }
    public void setMainStoreLocation(String mainStoreLocation) { this.mainStoreLocationCode = mainStoreLocation; }

    public String getStockRoomLocation() { return stockRoomLocationCode; }
    public void setStockRoomLocation(String stockRoomLocation) { this.stockRoomLocationCode = stockRoomLocation; }

    public String getStoreLocationCode() { return mainStoreLocationCode; }
    public void setStoreLocationCode(String storeLocationCode) { this.mainStoreLocationCode = storeLocationCode; }

    public String getStockLocationCode() { return stockRoomLocationCode; }
    public void setStockLocationCode(String stockLocationCode) { this.stockRoomLocationCode = stockLocationCode; }

    public String getLinkedStoreLocation() { return mainStoreLocationCode; }
    public void setLinkedStoreLocation(String linkedStoreLocation) { this.mainStoreLocationCode = linkedStoreLocation; }

    public String getLinkedStockRoom() { return stockRoomLocationCode; }
    public void setLinkedStockRoom(String linkedStockRoom) { this.stockRoomLocationCode = linkedStockRoom; }

    public String getLocationCode() {
        if (mainStoreLocationCode != null && !mainStoreLocationCode.isBlank()) return mainStoreLocationCode;
        return stockRoomLocationCode;
    }
    public void setLocationCode(String locationCode) {
        if (this.mainStoreLocationCode == null || this.mainStoreLocationCode.isBlank()) {
            this.mainStoreLocationCode = locationCode;
        }
    }
}

