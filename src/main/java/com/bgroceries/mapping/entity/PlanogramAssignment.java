package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "planogram_assignment", indexes = {
    @Index(name = "idx_pga_loc_prod", columnList = "location_id, product_id"),
    @Index(name = "idx_pga_prod", columnList = "product_id"),
    @Index(name = "idx_pga_loc", columnList = "location_id"),
    @Index(name = "idx_pga_validity", columnList = "valid_from, valid_to")
})
public class PlanogramAssignment {

    @Id
    @Column(length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationCode location;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer facings = 1;

    @Column(name = "min_qty", nullable = false)
    private Integer minQty = 5;

    @Column(name = "max_qty", nullable = false)
    private Integer maxQty = 20;

    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = true;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public PlanogramAssignment() {}

    public PlanogramAssignment(String id, LocationCode location, Product product, Integer facings, Integer minQty, Integer maxQty, Boolean isPrimary, LocalDateTime validFrom, LocalDateTime validTo) {
        this.id = id;
        this.location = location;
        this.product = product;
        this.facings = facings;
        this.minQty = minQty;
        this.maxQty = maxQty;
        this.isPrimary = isPrimary;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }


    @PrePersist
    public void onPrePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (validFrom == null) validFrom = LocalDateTime.now();
        if (facings == null || facings < 1) facings = 1;
        if (minQty == null || minQty < 0) minQty = 5;
        if (maxQty == null || maxQty < minQty) maxQty = Math.max(minQty * 2, 20);
        if (isPrimary == null) isPrimary = true;
    }

    @PreUpdate
    public void onPreUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isActive(LocalDateTime now) {
        if (now == null) now = LocalDateTime.now();
        boolean afterStart = validFrom == null || !now.isBefore(validFrom);
        boolean beforeEnd = validTo == null || now.isBefore(validTo);
        return afterStart && beforeEnd;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public LocationCode getLocation() { return location; }
    public void setLocation(LocationCode location) { this.location = location; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
