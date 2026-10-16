package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_room_location_codes", indexes = {
    @Index(name = "idx_srloc_code", columnList = "code"),
    @Index(name = "idx_srloc_barcode", columnList = "barcode"),
    @Index(name = "idx_srloc_zone", columnList = "zone")
})
public class StockRoomLocationCode extends LocationCode {
    public StockRoomLocationCode() { setArea("STOCK_ROOM"); }
}
