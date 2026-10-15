package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.LocationAlias;
import java.time.LocalDateTime;

public class LocationAliasDto {
    private String id;
    private String locationId;
    private String aliasCode;
    private String scheme;
    private LocalDateTime createdAt;

    public LocationAliasDto() {}

    public static LocationAliasDto fromEntity(LocationAlias a) {
        if (a == null) return null;
        LocationAliasDto dto = new LocationAliasDto();
        dto.setId(a.getId());
        dto.setLocationId(a.getLocationId());
        dto.setAliasCode(a.getAliasCode());
        dto.setScheme(a.getScheme());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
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
