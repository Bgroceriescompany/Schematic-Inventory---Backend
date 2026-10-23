package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "warehouse_location_codes", indexes = {
    @Index(name = "idx_whloc_code", columnList = "code"),
    @Index(name = "idx_whloc_barcode", columnList = "barcode"),
    @Index(name = "idx_whloc_zone", columnList = "zone")
})
public class WarehouseLocationCode extends LocationCode {
    public WarehouseLocationCode() { setArea("WAREHOUSE"); }
}
