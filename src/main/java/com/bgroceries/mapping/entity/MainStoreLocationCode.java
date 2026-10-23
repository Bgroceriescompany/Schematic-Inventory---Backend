package com.bgroceries.mapping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "main_store_location_codes", indexes = {
    @Index(name = "idx_msloc_code", columnList = "code"),
    @Index(name = "idx_msloc_barcode", columnList = "barcode"),
    @Index(name = "idx_msloc_zone", columnList = "zone")
})
public class MainStoreLocationCode extends LocationCode {
    public MainStoreLocationCode() { setArea("STORE"); }
}
