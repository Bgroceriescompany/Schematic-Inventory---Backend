package com.bgroceries.mapping.dto;

public class SaveProductRequest {
    private static final java.util.Set<String> CATALOG_KEYS = java.util.Set.of(
            "brand", "supplier", "country", "partNumber", "averageCost", "standardCost", "createDate",
            "onPo", "onSo", "onCon", "availableStock", "serial", "expire", "expiryDate", "allowDiscount",
            "tax", "outOfStock", "favorite", "useKiosk");
    private final java.util.Map<String, Object> catalogFields = new java.util.LinkedHashMap<>();

    @com.fasterxml.jackson.annotation.JsonAnySetter
    public void readCatalogField(String key, Object value) {
        if (CATALOG_KEYS.contains(key) && (value == null || value instanceof Number
                || value instanceof String || value instanceof Boolean)) catalogFields.put(key, value);
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public java.util.Map<String, Object> getCatalogFields() { return catalogFields; }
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
    private String mainStoreLocationCode;
    private String stockRoomLocationCode;
    private String mainStoreLocation;
    private String stockRoomLocation;
    private String storeLocationCode;
    private String stockLocationCode;
    private String linkedStoreLocation;
    private String linkedStockRoom;
    private String locationCode;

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
    public void setProductGroup(String productGroup) {
        this.productGroup = productGroup;
        catalogFields.put("productGroup", productGroup);
    }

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

    public String getMainStoreLocationCode() {
        if (mainStoreLocationCode != null && !mainStoreLocationCode.trim().isEmpty()) return mainStoreLocationCode.trim();
        if (mainStoreLocation != null && !mainStoreLocation.trim().isEmpty()) return mainStoreLocation.trim();
        if (storeLocationCode != null && !storeLocationCode.trim().isEmpty()) return storeLocationCode.trim();
        if (linkedStoreLocation != null && !linkedStoreLocation.trim().isEmpty()) return linkedStoreLocation.trim();
        if (locationCode != null && !locationCode.trim().isEmpty()) return locationCode.trim();
        return null;
    }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStockRoomLocationCode() {
        if (stockRoomLocationCode != null && !stockRoomLocationCode.trim().isEmpty()) return stockRoomLocationCode.trim();
        if (stockRoomLocation != null && !stockRoomLocation.trim().isEmpty()) return stockRoomLocation.trim();
        if (stockLocationCode != null && !stockLocationCode.trim().isEmpty()) return stockLocationCode.trim();
        if (linkedStockRoom != null && !linkedStockRoom.trim().isEmpty()) return linkedStockRoom.trim();
        return null;
    }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    public String getMainStoreLocation() { return getMainStoreLocationCode(); }
    public void setMainStoreLocation(String mainStoreLocation) { this.mainStoreLocation = mainStoreLocation; }

    public String getStockRoomLocation() { return getStockRoomLocationCode(); }
    public void setStockRoomLocation(String stockRoomLocation) { this.stockRoomLocation = stockRoomLocation; }

    public String getStoreLocationCode() { return getMainStoreLocationCode(); }
    public void setStoreLocationCode(String storeLocationCode) { this.storeLocationCode = storeLocationCode; }

    public String getStockLocationCode() { return getStockRoomLocationCode(); }
    public void setStockLocationCode(String stockLocationCode) { this.stockLocationCode = stockLocationCode; }

    public String getLinkedStoreLocation() { return getMainStoreLocationCode(); }
    public void setLinkedStoreLocation(String linkedStoreLocation) { this.linkedStoreLocation = linkedStoreLocation; }

    public String getLinkedStockRoom() { return getStockRoomLocationCode(); }
    public void setLinkedStockRoom(String linkedStockRoom) { this.linkedStockRoom = linkedStockRoom; }

    public String getLocationCode() { return getMainStoreLocationCode(); }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }
}
