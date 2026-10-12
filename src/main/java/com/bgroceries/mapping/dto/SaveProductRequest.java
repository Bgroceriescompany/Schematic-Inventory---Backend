package com.bgroceries.mapping.dto;

public class SaveProductRequest {
    private String id;
    private String sku;
    private String code;
    private String nameEn;
    private String nameKm;
    private String name;
    private String nameKh;
    private String description;
    private String category;
    private String categoryDesc;
    private String productGroup;
    private String barcode;
    private String barCode;
    private Double price;
    private Double basePrice;
    private String unit;
    private String uom;
    private Integer stockQty;
    private Integer onHand;
    private Integer stock;
    private String image;
    private String imageUrl;
    private String status;
    private Boolean active;

    public SaveProductRequest() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSku() {
        if (sku != null && !sku.trim().isEmpty()) return sku.trim();
        if (code != null && !code.trim().isEmpty()) return code.trim();
        return null;
    }
    public void setSku(String sku) { this.sku = sku; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNameEn() {
        if (nameEn != null && !nameEn.trim().isEmpty()) return nameEn.trim();
        if (name != null && !name.trim().isEmpty()) return name.trim();
        if (description != null && !description.trim().isEmpty()) return description.trim();
        return null;
    }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() {
        if (nameKm != null && !nameKm.trim().isEmpty()) return nameKm.trim();
        if (nameKh != null && !nameKh.trim().isEmpty()) return nameKh.trim();
        return null;
    }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameKh() { return nameKh; }
    public void setNameKh(String nameKh) { this.nameKh = nameKh; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() {
        if (category != null && !category.trim().isEmpty()) return category.trim();
        if (productGroup != null && !productGroup.trim().isEmpty()) return productGroup.trim();
        return null;
    }
    public void setCategory(String category) { this.category = category; }

    public String getCategoryDesc() { return categoryDesc; }
    public void setCategoryDesc(String categoryDesc) { this.categoryDesc = categoryDesc; }

    public String getProductGroup() { return productGroup; }
    public void setProductGroup(String productGroup) { this.productGroup = productGroup; }

    public String getBarcode() {
        if (barcode != null && !barcode.trim().isEmpty()) return barcode.trim();
        if (barCode != null && !barCode.trim().isEmpty()) return barCode.trim();
        return null;
    }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getBarCode() { return barCode; }
    public void setBarCode(String barCode) { this.barCode = barCode; }

    public Double getPrice() {
        if (price != null) return price;
        if (basePrice != null) return basePrice;
        return null;
    }
    public void setPrice(Double price) { this.price = price; }

    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }

    public String getUnit() {
        if (unit != null && !unit.trim().isEmpty()) return unit.trim();
        if (uom != null && !uom.trim().isEmpty()) return uom.trim();
        return null;
    }
    public void setUnit(String unit) { this.unit = unit; }

    public String getUom() { return uom; }
    public void setUom(String uom) { this.uom = uom; }

    public Integer getStockQty() {
        if (stockQty != null) return stockQty;
        if (onHand != null) return onHand;
        if (stock != null) return stock;
        return null;
    }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }

    public Integer getOnHand() { return onHand; }
    public void setOnHand(Integer onHand) { this.onHand = onHand; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getImage() {
        if (image != null && !image.trim().isEmpty()) return image.trim();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) return imageUrl.trim();
        return null;
    }
    public void setImage(String image) { this.image = image; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getStatus() {
        if (status != null && !status.trim().isEmpty()) return status.trim();
        if (active != null) return active ? "ACTIVE" : "INACTIVE";
        return "ACTIVE";
    }
    public void setStatus(String status) { this.status = status; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
