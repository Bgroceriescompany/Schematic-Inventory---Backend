package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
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

    @Column(name = "image", columnDefinition = "TEXT")
    private String image;

    @Column(name = "status", length = 50)
    private String status;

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

    // Frontend compatibility getters
    public String getCode() { return sku; }
    public String getName() { return nameEn; }
    public String getNameKh() { return nameKm; }
    public String getBarCode() { return barcode; }
    public Double getBasePrice() { return price; }
    public String getUom() { return unit; }
    public Integer getOnHand() { return stockQty; }
    public Integer getStock() { return stockQty; }
    public String getImageUrl() { return image; }
}
