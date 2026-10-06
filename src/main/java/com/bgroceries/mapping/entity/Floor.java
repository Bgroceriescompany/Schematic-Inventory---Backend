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

    public Floor() {}

    public Floor(String id, String tableId, int number) {
        this.id = id;
        this.tableId = tableId;
        this.number = number;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTableId() { return tableId; }
    public void setTableId(String tableId) { this.tableId = tableId; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
}
