package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Run against a disposable PostgreSQL clone, never the working store database. */
@DataJpaTest(showSql = false, properties = {"spring.jpa.hibernate.ddl-auto=validate", "spring.jpa.show-sql=false"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named = "LOCATION_SPLIT_TEST_URL", matches = "jdbc:postgresql://localhost:5432/mapping_location_split_qa_.*")
class SeparateLocationTablesIntegrationTest {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("LOCATION_SPLIT_TEST_URL"));
    }

    @Autowired LocationCodeRepository locations;
    @Autowired EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;

    @Test
    void migrationPreservesEveryLocationAndHistoryReference() {
        long oldCount = count("location_codes_legacy_backup");
        assertEquals(oldCount, count("main_store_location_codes") + count("stock_room_location_codes") + count("warehouse_location_codes"));
        assertEquals(oldCount, locations.count());
        assertEquals(oldCount, count("location_code_registry"));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM stock_on_hand s LEFT JOIN location_code_registry r ON r.id=s.location_id WHERE r.id IS NULL", Long.class));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM location_alias a LEFT JOIN location_code_registry r ON r.id=a.location_id WHERE r.id IS NULL", Long.class));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM stock_movement m LEFT JOIN location_code_registry f ON f.id=m.from_location_id LEFT JOIN location_code_registry t ON t.id=m.to_location_id WHERE (m.from_location_id IS NOT NULL AND f.id IS NULL) OR (m.to_location_id IS NOT NULL AND t.id IS NULL)", Long.class));
        assertTrue(locations.findMainStoreLocations().stream().allMatch(MainStoreLocationCode.class::isInstance));
        assertTrue(locations.findStockRoomLocations().stream().allMatch(StockRoomLocationCode.class::isInstance));
        StockOnHand stock = entityManager.createQuery("SELECT s FROM StockOnHand s", StockOnHand.class).setMaxResults(1).getSingleResult();
        assertNotNull(stock.getLocation().getCode());
        assertEquals(1, rowCount("location_code_registry", stock.getLocation().getId()));
    }

    @Test
    void genericAndBulkWritesUseThreeTablesAndLinksSurviveReload() {
        LocationCode main = location("qa-split-main", "QA-SPLIT-MAIN", "STORE");
        LocationCode room = location("qa-split-room", "QA-SPLIT-ROOM", "STOCK_ROOM");
        LocationCode warehouse = location("qa-split-wh", "QA-SPLIT-WH", "WAREHOUSE");
        main.setLinkedStockRoom(room.getCode());
        room.setLinkedStoreLocation(main.getCode());
        room.setLinkedWarehouseLocations(List.of(warehouse.getCode()));
        warehouse.setLinkedStockRoom(room.getCode());
        locations.saveAll(List.of(main, room, warehouse));
        entityManager.flush();
        entityManager.clear();
        assertEquals(1, rowCount("main_store_location_codes", main.getId()));
        assertEquals(1, rowCount("stock_room_location_codes", room.getId()));
        assertEquals(1, rowCount("warehouse_location_codes", warehouse.getId()));
        assertEquals(0, rowCount("main_store_location_codes", warehouse.getId()));
        assertInstanceOf(WarehouseLocationCode.class, locations.findById(warehouse.getId()).orElseThrow());
        assertEquals(List.of("QA-SPLIT-WH"), locations.findById(room.getId()).orElseThrow().getLinkedWarehouseLocations());
        assertEquals("QA-SPLIT-ROOM", locations.findById(main.getId()).orElseThrow().getLinkedStockRoom());
        assertEquals("QA-SPLIT-ROOM", locations.findById(warehouse.getId()).orElseThrow().getLinkedStockRoom());

        LocationCode saved = locations.findById(warehouse.getId()).orElseThrow();
        saved.setCode("QA-SPLIT-WH-RENAMED");
        saved.setFullCode(saved.getCode());
        locations.save(saved);
        entityManager.flush();
        assertEquals(saved.getCode(), jdbc.queryForObject("SELECT code FROM location_code_registry WHERE id=?", String.class, saved.getId()));
        locations.deleteById(saved.getId());
        entityManager.flush();
        assertEquals(0, rowCount("warehouse_location_codes", saved.getId()));
        assertEquals(0, rowCount("location_code_registry", saved.getId()));
    }

    @Test
    void duplicateCodeAcrossAreasIsRejected() {
        locations.save(location("qa-split-dup-main", "QA-SPLIT-DUP", "STORE"));
        entityManager.flush();
        assertThrows(RuntimeException.class, () -> {
            locations.save(location("qa-split-dup-wh", "QA-SPLIT-DUP", "WAREHOUSE"));
            entityManager.flush();
        });
    }

    @Test
    void existingIdentityCannotBeWrittenToAnotherArea() {
        locations.save(location("qa-split-fixed", "QA-SPLIT-FIXED", "STORE"));
        entityManager.flush();
        entityManager.clear();
        assertThrows(RuntimeException.class, () -> {
            locations.save(location("qa-split-fixed", "QA-SPLIT-FIXED-WH", "WAREHOUSE"));
            entityManager.flush();
        });
    }

    @Test
    void deletingLocationWithStockIsStillRestricted() {
        String id = jdbc.queryForObject("SELECT location_id FROM stock_on_hand LIMIT 1", String.class);
        assertNotNull(id);
        assertThrows(RuntimeException.class, () -> { locations.deleteById(id); entityManager.flush(); });
    }

    private LocationCode location(String id, String code, String area) {
        // Deliberately start as Main Store: the repository must route by final area.
        LocationCode location = LocationCode.create();
        location.setId(id);
        location.setCode(code);
        location.setArea(area);
        return location;
    }
    private long count(String table) { return jdbc.queryForObject("SELECT count(*) FROM " + table, Long.class); }
    private int rowCount(String table, String id) { return jdbc.queryForObject("SELECT count(*) FROM " + table + " WHERE id=?", Integer.class, id); }
}
