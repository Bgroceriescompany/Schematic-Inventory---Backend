package com.bgroceries.mapping.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class CreatePlanogramAssignmentRequest {
    @NotBlank(message = "Location ID is required")
    private String locationId;

    @NotBlank(message = "Product ID is required")
    private String productId;

    @Min(value = 1, message = "Facings must be at least 1")
    private Integer facings = 1;

    @Min(value = 0, message = "Min quantity must be non-negative")
    private Integer minQty = 5;

    @Min(value = 1, message = "Max quantity must be at least 1")
    private Integer maxQty = 20;

    private Boolean isPrimary = true;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    public CreatePlanogramAssignmentRequest() {}

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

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
}
