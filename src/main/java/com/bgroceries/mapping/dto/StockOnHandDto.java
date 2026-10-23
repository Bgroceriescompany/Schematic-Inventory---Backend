package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.StockOnHand;
import java.time.LocalDateTime;

public class StockOnHandDto {
    private String id;
    private String productId;
    private String productSku;
    private String productNameEn;
    private String productNameKm;
    private String productBarcode;
    private String productUnit;
    private String locationId;
    private String locationCode;
    private String locationFullCode;
    private String locationArea;
    private String locationZone;
    private String batchNo;
    private String expiryDate;
    private Integer qty;
    private Long version;
    private LocalDateTime updatedAt;

    public StockOnHandDto() {}

    public static StockOnHandDto fromEntity(StockOnHand soh) {
        StockOnHandDto dto = new StockOnHandDto();
        dto.setId(soh.getId());
        dto.setBatchNo(soh.getBatchNo());
        dto.setExpiryDate(soh.getExpiryDate());
        dto.setQty(soh.getQty());
        dto.setVersion(soh.getVersion());
        dto.setUpdatedAt(soh.getUpdatedAt());

        if (soh.getProduct() != null) {
            dto.setProductId(soh.getProduct().getId());
            dto.setProductSku(soh.getProduct().getSku());
            dto.setProductNameEn(soh.getProduct().getNameEn());
            dto.setProductNameKm(soh.getProduct().getNameKm());
            dto.setProductBarcode(soh.getProduct().getBarcode());
            dto.setProductUnit(soh.getProduct().getUnit());
        }

        if (soh.getLocation() != null) {
            dto.setLocationId(soh.getLocation().getId());
            dto.setLocationCode(soh.getLocation().getCode());
            dto.setLocationFullCode(soh.getLocation().getFullCode());
            dto.setLocationArea(soh.getLocation().getArea());
            dto.setLocationZone(soh.getLocation().getZone());
        }

        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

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

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
