package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_posts", indexes = {
    @Index(name = "idx_audit_created_at", columnList = "created_at"),
    @Index(name = "idx_audit_type", columnList = "type"),
    @Index(name = "idx_audit_status", columnList = "status"),
    @Index(name = "idx_audit_loc_code", columnList = "location_code"),
    @Index(name = "idx_audit_main_store_loc", columnList = "main_store_location_code"),
    @Index(name = "idx_audit_stock_room_loc", columnList = "stock_room_location_code")
})
public class AuditPost {

    @Transient
    private String photoProofUrl;
    public String getPhotoProofUrl() { return photoProofUrl; }
    public void setPhotoProofUrl(String photoProofUrl) { this.photoProofUrl = photoProofUrl; }

    @Id
    @Column(length = 64)
    private String id; // e.g. "AUD-8921"

    @Column(name = "type", nullable = false, length = 50)
    private String type; // REFILL | STOCK_AUDIT | RELOCATION | EXPIRY_CHECK | DISCREPANCY | PLANOGRAM_UPDATE

    @Column(name = "author_id", length = 64)
    private String authorId;

    @Column(name = "author_username", length = 100)
    private String authorUsername;

    @Column(name = "author_full_name", length = 255)
    private String authorFullName;

    @Column(name = "author_role", length = 50)
    private String authorRole;

    @Column(name = "author_avatar_bg", length = 30)
    private String authorAvatarBg;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "location_code", length = 100)
    private String locationCode;

    @Column(name = "main_store_location_code", length = 100)
    private String mainStoreLocationCode;

    @Column(name = "stock_room_location_code", length = 100)
    private String stockRoomLocationCode;

    @Column(name = "location_name", length = 255)
    private String locationName;

    @Column(name = "product_sku", length = 100)
    private String productSku;

    @Column(name = "product_name", length = 255)
    private String productName;

    @Column(name = "product_category", length = 100)
    private String productCategory;

    @Column(name = "product_image", columnDefinition = "TEXT")
    private String productImage;

    @Column(name = "quantity_before")
    private Integer quantityBefore = 0;

    @Column(name = "quantity_after")
    private Integer quantityAfter = 0;

    @Column(name = "quantity_change")
    private Integer quantityChange = 0;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "status", length = 50)
    private String status = "VERIFIED"; // VERIFIED | FLAGGED | PENDING | REJECTED

    @Column(name = "proof_badge", length = 255)
    private String proofBadge;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "tags_json", columnDefinition = "TEXT")
    private String tagsJson; // JSON array: ["#Refill", "#Beverage"]

    @Column(name = "likes_json", columnDefinition = "TEXT")
    private String likesJson; // JSON array of usernames: ["admin", "staff"]

    @Column(name = "comments_json", columnDefinition = "TEXT")
    private String commentsJson; // JSON array of comments

    public AuditPost() {
        this.createdAt = LocalDateTime.now();
    }

    public AuditPost(String id, String type, String authorUsername, String authorFullName, String authorRole,
                     String locationCode, String productSku, String productName, Integer quantityChange,
                     String status, String note) {
        this.id = id;
        this.type = type;
        this.authorUsername = authorUsername;
        this.authorFullName = authorFullName;
        this.authorRole = authorRole;
        this.locationCode = locationCode;
        this.productSku = productSku;
        this.productName = productName;
        this.quantityChange = quantityChange;
        this.status = status != null ? status : "VERIFIED";
        this.note = note;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void onPrePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public String getAuthorFullName() { return authorFullName; }
    public void setAuthorFullName(String authorFullName) { this.authorFullName = authorFullName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }

    public String getAuthorAvatarBg() { return authorAvatarBg; }
    public void setAuthorAvatarBg(String authorAvatarBg) { this.authorAvatarBg = authorAvatarBg; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getMainStoreLocationCode() { return mainStoreLocationCode != null ? mainStoreLocationCode : locationCode; }
    public void setMainStoreLocationCode(String mainStoreLocationCode) { this.mainStoreLocationCode = mainStoreLocationCode; }

    public String getStockRoomLocationCode() { return stockRoomLocationCode; }
    public void setStockRoomLocationCode(String stockRoomLocationCode) { this.stockRoomLocationCode = stockRoomLocationCode; }

    public String getMainStoreLocation() { return getMainStoreLocationCode(); }
    public void setMainStoreLocation(String s) { setMainStoreLocationCode(s); }

    public String getStockRoomLocation() { return getStockRoomLocationCode(); }
    public void setStockRoomLocation(String s) { setStockRoomLocationCode(s); }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductCategory() { return productCategory; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }

    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }

    public Integer getQuantityBefore() { return quantityBefore; }
    public void setQuantityBefore(Integer quantityBefore) { this.quantityBefore = quantityBefore; }

    public Integer getQuantityAfter() { return quantityAfter; }
    public void setQuantityAfter(Integer quantityAfter) { this.quantityAfter = quantityAfter; }

    public Integer getQuantityChange() { return quantityChange; }
    public void setQuantityChange(Integer quantityChange) { this.quantityChange = quantityChange; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getProofBadge() { return proofBadge; }
    public void setProofBadge(String proofBadge) { this.proofBadge = proofBadge; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getTagsJson() { return tagsJson; }
    public void setTagsJson(String tagsJson) { this.tagsJson = tagsJson; }

    public String getLikesJson() { return likesJson; }
    public void setLikesJson(String likesJson) { this.likesJson = likesJson; }

    public String getCommentsJson() { return commentsJson; }
    public void setCommentsJson(String commentsJson) { this.commentsJson = commentsJson; }
}
