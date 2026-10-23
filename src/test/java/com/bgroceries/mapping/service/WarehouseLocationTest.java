package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.LocationCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WarehouseLocationTest {
    @Test
    void explicitAreaControlsStorageInsteadOfCodePrefixes() {
        LocationCode main = LocationCode.create("STORE");
        main.setCode("SR-CUSTOM-CODE");
        assertTrue(main.isMainStore());
        assertFalse(main.isStockRoom());
        assertInstanceOf(com.bgroceries.mapping.entity.MainStoreLocationCode.class, LocationCode.forStorage(main));
        main.setArea("WAREHOUSE");
        assertFalse(main.isStockRoom());
        assertInstanceOf(com.bgroceries.mapping.entity.WarehouseLocationCode.class, LocationCode.forStorage(main));
    }
    @Test
    void stockRoomKeepsWarehouseAndMainStoreLinksAcrossJsonReload() throws Exception {
        ObjectMapper mapper = new ObjectMapper().disable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        LocationCode room = LocationCode.create();
        room.setCode("SR-01");
        room.setArea("STOCK_ROOM");
        room.setLinkedStoreLocation("BG01-MAIN");
        room.setLinkedWarehouseLocations(java.util.List.of("WH-01", "WH-02"));
        LocationCode restored = mapper.readValue(mapper.writeValueAsString(room), LocationCode.class);
        assertEquals("STOCK_ROOM", restored.getArea());
        assertEquals("BG01-MAIN", restored.getLinkedStoreLocation());
        assertEquals(java.util.List.of("WH-01", "WH-02"), restored.getLinkedWarehouseLocations());
        restored.setLinkedWarehouseLocations(java.util.Collections.emptyList());
        assertEquals("", restored.getLinkedWarehouse());
        assertEquals("BG01-MAIN", restored.getLinkedStoreLocation());
    }
    @Test
    void warehouseRemainsDistinctAcrossJsonRoundTrip() throws Exception {
        ObjectMapper mapper = new ObjectMapper().disable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        LocationCode location = mapper.readValue("{\"code\":\"WH-A01\",\"area\":\"WAREHOUSE\",\"locationType\":\"WAREHOUSE\"}", LocationCode.class);
        assertEquals("WAREHOUSE", location.getArea());
        assertEquals("WAREHOUSE", location.getLocationType());
        assertFalse(location.isMainStore());
        assertFalse(location.isStockRoom());
        assertNull(location.getStockRoomLocationCode());
        LocationCode restored = mapper.readValue(mapper.writeValueAsString(location), LocationCode.class);
        assertEquals("WAREHOUSE", restored.getArea());
        assertFalse(restored.isStockRoom());
    }

    @Test
    void stockRoomAliasesStillWork() {
        LocationCode location = LocationCode.create();
        location.setArea("STOCK ROOM");
        assertEquals("STOCK_ROOM", location.getArea());
        assertTrue(location.isStockRoom());
        location.setArea("WAREHOUSE");
        assertFalse(location.isStockRoom());
        location.setArea("STORE");
        assertTrue(location.isMainStore());
    }
}
