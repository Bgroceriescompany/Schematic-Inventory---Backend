package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "location_alias", indexes = {
    @Index(name = "idx_alias_code", columnList = "alias_code"),
    @Index(name = "idx_alias_loc_id", columnList = "location_id"),
    @Index(name = "idx_alias_scheme", columnList = "scheme")
})
public class LocationAlias {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "location_id", nullable = false, length = 64)
    private String locationId;

    @Column(name = "alias_code", nullable = false, unique = true, length = 150)
    private String aliasCode;

    @Column(name = "scheme", nullable = false, length = 50)
    private String scheme; // CANONICAL, OLD_APP, WORKBOOK, STAFF_GUIDE, BARCODE

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public LocationAlias() {}

    public LocationAlias(String id, String locationId, String aliasCode, String scheme) {
        this.id = id;
        this.locationId = locationId;
        this.aliasCode = aliasCode;
        this.scheme = scheme;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getAliasCode() { return aliasCode; }
    public void setAliasCode(String aliasCode) { this.aliasCode = aliasCode; }

    public String getScheme() { return scheme; }
    public void setScheme(String scheme) { this.scheme = scheme; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
