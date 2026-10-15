package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.PlanogramAssignment;
import java.time.LocalDateTime;

public class PlanogramAssignmentDto {
    private String id;
    private String locationId;
    private String locationCode;
    private String locationFullCode;
    private String locationArea;
    private String locationZone;
    private String locationAisle;
    private String locationBay;
    private String locationShelf;
    private String productId;
    private String productSku;
    private String productNameEn;
    private String productNameKm;
    private String productBarcode;
    private String productUnit;
    private String productCategory;
    private String temperatureClass;
    private Integer facings;
    private Integer minQty;
    private Integer maxQty;
    private Boolean isPrimary;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PlanogramAssignmentDto() {}

    public static PlanogramAssignmentDto fromEntity(PlanogramAssignment pa) {
        PlanogramAssignmentDto dto = new PlanogramAssignmentDto();
        dto.setId(pa.getId());
        dto.setFacings(pa.getFacings());
        dto.setMinQty(pa.getMinQty());
        dto.setMaxQty(pa.getMaxQty());
        dto.setIsPrimary(pa.getIsPrimary());
        dto.setValidFrom(pa.getValidFrom());
        dto.setValidTo(pa.getValidTo());
        dto.setActive(pa.isActive(LocalDateTime.now()));
        dto.setCreatedAt(pa.getCreatedAt());
        dto.setUpdatedAt(pa.getUpdatedAt());

        if (pa.getLocation() != null) {
            dto.setLocationId(pa.getLocation().getId());
            dto.setLocationCode(pa.getLocation().getCode());
            dto.setLocationFullCode(pa.getLocation().getFullCode());
            dto.setLocationArea(pa.getLocation().getArea());
            dto.setLocationZone(pa.getLocation().getZone());
            dto.setLocationAisle(pa.getLocation().getAisle());
            dto.setLocationBay(pa.getLocation().getBay());
            dto.setLocationShelf(pa.getLocation().getShelf());
        }

        if (pa.getProduct() != null) {
            dto.setProductId(pa.getProduct().getId());
            dto.setProductSku(pa.getProduct().getSku());
            dto.setProductNameEn(pa.getProduct().getNameEn());
            dto.setProductNameKm(pa.getProduct().getNameKm());
            dto.setProductBarcode(pa.getProduct().getBarcode());
            dto.setProductUnit(pa.getProduct().getUnit());
            dto.setProductCategory(pa.getProduct().getCategory());
            dto.setTemperatureClass(pa.getProduct().getTemperatureClass());
        }

        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationFullCode() { return locationFullCode; }
    public void setLocationFullCode(String locationFullCode) { this.locationFullCode = locationFullCode; }

    public String getLocationArea() { return locationArea; }
    public void setLocationArea(String locationArea) { this.locationArea = locationArea; }

    public String getLocationZone() { return locationZone; }
    public void setLocationZone(String locationZone) { this.locationZone = locationZone; }

    public String getLocationAisle() { return locationAisle; }
    public void setLocationAisle(String locationAisle) { this.locationAisle = locationAisle; }

    public String getLocationBay() { return locationBay; }
    public void setLocationBay(String locationBay) { this.locationBay = locationBay; }

    public String getLocationShelf() { return locationShelf; }
    public void setLocationShelf(String locationShelf) { this.locationShelf = locationShelf; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductNameEn() { return productNameEn; }
    public void setProductNameEn(String productNameEn) { this.productNameEn = productNameEn; }

    public String getProductNameKm() { return productNameKm; }
    public void setProductNameKm(String productNameKm) { this.productNameKm = productNameKm; }

    public String getProductBarcode() { return productBarcode; }
    public void setProductBarcode(String productBarcode) { this.productBarcode = productBarcode; }

    public String getProductUnit() { return productUnit; }
    public void setProductUnit(String productUnit) { this.productUnit = productUnit; }

    public String getProductCategory() { return productCategory; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }

    public String getTemperatureClass() { return temperatureClass; }
    public void setTemperatureClass(String temperatureClass) { this.temperatureClass = temperatureClass; }

    public Integer getFacings() { return facings; }
    public void setFacings(Integer facings) { this.facings = facings; }

    public Integer getMinQty() { return minQty; }
    public void setMinQty(Integer minQty) { this.minQty = minQty; }

    public Integer getMaxQty() { return maxQty; }
    public void setMaxQty(Integer maxQty) { this.maxQty = maxQty; }

    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean primary) { isPrimary = primary; }

    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }

    public LocalDateTime getValidTo() { return validTo; }
    public void setValidTo(LocalDateTime validTo) { this.validTo = validTo; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
