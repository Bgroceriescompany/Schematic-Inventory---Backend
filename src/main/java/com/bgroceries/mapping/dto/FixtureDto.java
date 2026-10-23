package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.Fixture;
import java.time.LocalDateTime;

public class FixtureDto {
    private String id;
    private String zoneId;
    private String zoneCode;
    private String zoneName;
    private String areaType;
    private String fixtureCode;
    private String fixtureType;
    private String modelNo;
    private Integer lengthMm;
    private Integer depthMm;
    private Integer heightMm;
    private Double tempMinC;
    private Double tempMaxC;
    private Integer tiers;
    private Integer bays;
    private String faces;
    private String name;
    private String nameKm;
    private boolean active;
    private int generatedLocationCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FixtureDto() {}

    public static FixtureDto fromEntity(Fixture f) {
        if (f == null) return null;
        FixtureDto dto = new FixtureDto();
        dto.setId(f.getId());
        dto.setZoneId(f.getZoneId());
        dto.setAreaType(f.getAreaType());
        dto.setFixtureCode(f.getFixtureCode());
        dto.setFixtureType(f.getFixtureType());
        dto.setModelNo(f.getModelNo());
        dto.setLengthMm(f.getLengthMm());
        dto.setDepthMm(f.getDepthMm());
        dto.setHeightMm(f.getHeightMm());
        dto.setTempMinC(f.getTempMinC());
        dto.setTempMaxC(f.getTempMaxC());
        dto.setTiers(f.getTiers());
        dto.setBays(f.getBays());
        dto.setFaces(f.getFaces());
        dto.setName(f.getName());
        dto.setNameKm(f.getNameKm());
        dto.setActive(f.isActive());
        dto.setCreatedAt(f.getCreatedAt());
        dto.setUpdatedAt(f.getUpdatedAt());
        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getAreaType() { return areaType; }
    public void setAreaType(String areaType) { this.areaType = areaType; }

    public String getFixtureCode() { return fixtureCode; }
    public void setFixtureCode(String fixtureCode) { this.fixtureCode = fixtureCode; }

    public String getFixtureType() { return fixtureType; }
    public void setFixtureType(String fixtureType) { this.fixtureType = fixtureType; }

    public String getModelNo() { return modelNo; }
    public void setModelNo(String modelNo) { this.modelNo = modelNo; }

    public Integer getLengthMm() { return lengthMm; }
    public void setLengthMm(Integer lengthMm) { this.lengthMm = lengthMm; }

    public Integer getDepthMm() { return depthMm; }
    public void setDepthMm(Integer depthMm) { this.depthMm = depthMm; }

    public Integer getHeightMm() { return heightMm; }
    public void setHeightMm(Integer heightMm) { this.heightMm = heightMm; }

    public Double getTempMinC() { return tempMinC; }
    public void setTempMinC(Double tempMinC) { this.tempMinC = tempMinC; }

    public Double getTempMaxC() { return tempMaxC; }
    public void setTempMaxC(Double tempMaxC) { this.tempMaxC = tempMaxC; }

    public Integer getTiers() { return tiers; }
    public void setTiers(Integer tiers) { this.tiers = tiers; }

    public Integer getBays() { return bays; }
    public void setBays(Integer bays) { this.bays = bays; }

    public String getFaces() { return faces; }
    public void setFaces(String faces) { this.faces = faces; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getGeneratedLocationCount() { return generatedLocationCount; }
    public void setGeneratedLocationCount(int generatedLocationCount) { this.generatedLocationCount = generatedLocationCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
