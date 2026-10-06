package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tables")
public class StoreTable {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "zone_id", nullable = false, length = 64)
    private String zoneId;

    @Column(nullable = false)
    private int number;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_km", nullable = false)
    private String nameKm;

    public StoreTable() {}

    public StoreTable(String id, String zoneId, int number, String nameEn, String nameKm) {
        this.id = id;
        this.zoneId = zoneId;
        this.number = number;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }
}
