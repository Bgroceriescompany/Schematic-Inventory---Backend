package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "floors")
public class Floor {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "table_id", nullable = false, length = 64)
    private String tableId;

    @Column(nullable = false)
    private int number;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "block_name", length = 50)
    private String blockName;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Column(name = "name_km", length = 100)
    private String nameKm;

    public Floor() {}

    public Floor(String id, String tableId, int number, String code, String blockName, String nameEn, String nameKm) {
        this.id = id;
        this.tableId = tableId;
        this.number = number;
        this.code = code;
        this.blockName = blockName;
        this.nameEn = nameEn;
        this.nameKm = nameKm;
    }

    public Floor(String id, String tableId, int number, String code, String nameEn, String nameKm) {
        this(id, tableId, number, code, null, nameEn, nameKm);
    }

    public Floor(String id, String tableId, int number) {
        this(id, tableId, number, null, null, null, null);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTableId() { return tableId; }
    public void setTableId(String tableId) { this.tableId = tableId; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getBlockName() { return blockName; }
    public void setBlockName(String blockName) { this.blockName = blockName; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }
}
