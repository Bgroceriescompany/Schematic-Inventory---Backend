package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "zones")
public class Zone {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 20)
    private String area; // STORE or STOCK_ROOM

    @Column(nullable = false)
    private int number;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_km", nullable = false)
    private String nameKm;

    public Zone() {}

    public Zone(String id, String area, int number, String nameEn, String nameKm) {
        this.id = id;
        this.area = area;
        this.number = number;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }
}
