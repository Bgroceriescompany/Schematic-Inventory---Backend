package com.bgroceries.mapping.dto;

import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

public class UpdatePlanogramAssignmentRequest {
    @Min(value = 1, message = "Facings must be at least 1")
    private Integer facings;

    @Min(value = 0, message = "Min quantity must be non-negative")
    private Integer minQty;

    @Min(value = 1, message = "Max quantity must be at least 1")
    private Integer maxQty;

    private Boolean isPrimary;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    public UpdatePlanogramAssignmentRequest() {}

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
