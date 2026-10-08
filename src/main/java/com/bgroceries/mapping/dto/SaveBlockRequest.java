package com.bgroceries.mapping.dto;

public class SaveBlockRequest {
    private String id;
    private String floorId;
    private Integer number;
    private String code;
    private String locationCode;
    private String cell;
    private String position;
    private String categoryDesc;
    private String categoryEn;
    private String categoryKm;
    private String productId;

    public SaveBlockRequest() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFloorId() { return floorId; }
    public void setFloorId(String floorId) { this.floorId = floorId; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLocationCode() { return locationCode; }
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
