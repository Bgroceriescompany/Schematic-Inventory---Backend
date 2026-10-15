package com.bgroceries.mapping.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "categories", indexes = {
    @Index(name = "idx_cat_code", columnList = "code", unique = true),
    @Index(name = "idx_cat_type", columnList = "category_type")
})
public class Category {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "name_kh", length = 255)
    private String nameKh;

    /**
     * Category scope / type:
     * - "PRODUCT": merchandise / stock inventory product category (Beverages, Snacks, etc.)
     * - "LOCATION": planogram & shelf location code schematic category (PET Drink, Shelf Zone, etc.)
     */
    @Column(name = "category_type", length = 50)
    @JsonProperty("categoryType")
    @JsonAlias({"type", "scope"})
    private String categoryType = "PRODUCT";

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Category() {
        this.categoryType = "PRODUCT";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Category(String id, String code, String description, String nameKh, boolean active) {
        this(id, code, description, nameKh, active, "PRODUCT");
    }

    public Category(String id, String code, String description, String nameKh, boolean active, String categoryType) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.nameKh = nameKh;
        this.active = active;
        this.categoryType = (categoryType != null && !categoryType.trim().isEmpty()) ? categoryType.toUpperCase().trim() : "PRODUCT";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    public void onPrePersist() {
        if (this.categoryType == null || this.categoryType.trim().isEmpty()) {
            this.categoryType = "PRODUCT";
        } else {
            this.categoryType = this.categoryType.toUpperCase().trim();
        }
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.updatedAt == null) this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onPreUpdate() {
        if (this.categoryType == null || this.categoryType.trim().isEmpty()) {
            this.categoryType = "PRODUCT";
        } else {
            this.categoryType = this.categoryType.toUpperCase().trim();
        }
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNameKh() { return nameKh; }
    public void setNameKh(String nameKh) { this.nameKh = nameKh; }

    public String getCategoryType() {
        return (categoryType == null || categoryType.trim().isEmpty()) ? "PRODUCT" : categoryType;
    }
    public void setCategoryType(String categoryType) {
        this.categoryType = (categoryType != null && !categoryType.trim().isEmpty()) ? categoryType.toUpperCase().trim() : "PRODUCT";
    }

    // Alias for 'type'
    @JsonProperty("type")
    public String getType() {
        return getCategoryType();
    }

    public void setType(String type) {
        setCategoryType(type);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
