package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "blocks")
public class Block {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "floor_id", nullable = false, length = 64)
    private String floorId;

    @Column(nullable = false)
    private int number;

    @Column(name = "product_id", length = 64)
    private String productId;

    public Block() {}

    public Block(String id, String floorId, int number, String productId) {
        this.id = id;
        this.floorId = floorId;
        this.number = number;
        this.productId = productId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFloorId() { return floorId; }
    public void setFloorId(String floorId) { this.floorId = floorId; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
}
