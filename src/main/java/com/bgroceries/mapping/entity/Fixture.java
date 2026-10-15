package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fixtures", indexes = {
    @Index(name = "idx_fixtures_code", columnList = "fixture_code"),
    @Index(name = "idx_fixtures_zone", columnList = "zone_id"),
    @Index(name = "idx_fixtures_type", columnList = "fixture_type"),
    @Index(name = "idx_fixtures_area", columnList = "area_type")
})
public class Fixture {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "zone_id", length = 64)
    private String zoneId;

    @Column(name = "area_type", nullable = false, length = 50)
    private String areaType = "MAIN"; // MAIN or STOCK_ROOM

    @Column(name = "fixture_code", nullable = false, unique = true, length = 100)
    private String fixtureCode;

    @Column(name = "fixture_type", nullable = false, length = 100)
    private String fixtureType; // GONDOLA, OPEN_CHILLER, LARGE_CHILLER, GLASS_DOOR_FREEZER, FRUIT_VEG_BASKET, CHEESE_DISPLAY, WINE_CABINET, CHECKOUT_RACK

    @Column(name = "model_no", length = 100)
    private String modelNo;

    @Column(name = "length_mm")
    private Integer lengthMm;

    @Column(name = "depth_mm")
    private Integer depthMm;

    @Column(name = "height_mm")
    private Integer heightMm;

    @Column(name = "temp_min_c")
    private Double tempMinC;

    @Column(name = "temp_max_c")
    private Double tempMaxC;

    @Column(name = "tiers")
    private Integer tiers = 1;

    @Column(name = "bays")
    private Integer bays = 1;

    @Column(name = "faces", length = 50)
    private String faces = "A";

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "name_km", length = 255)
    private String nameKm;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Fixture() {}

    public Fixture(String id, String zoneId, String areaType, String fixtureCode, String fixtureType,
                   String modelNo, Integer lengthMm, Integer depthMm, Integer heightMm,
                   Double tempMinC, Double tempMaxC, Integer tiers, Integer bays, String faces,
                   String name, String nameKm) {
        this.id = id;
        this.zoneId = zoneId;
        this.areaType = areaType != null ? areaType : "MAIN";
        this.fixtureCode = fixtureCode;
        this.fixtureType = fixtureType;
        this.modelNo = modelNo;
        this.lengthMm = lengthMm;
        this.depthMm = depthMm;
        this.heightMm = heightMm;
        this.tempMinC = tempMinC;
        this.tempMaxC = tempMaxC;
        this.tiers = tiers != null ? tiers : 1;
        this.bays = bays != null ? bays : 1;
        this.faces = faces != null ? faces : "A";
        this.name = name;
        this.nameKm = nameKm;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
