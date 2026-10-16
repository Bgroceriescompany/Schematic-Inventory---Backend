package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.StockMovement;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.StockMovementRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StockMovementServiceTest {

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @InjectMocks
    private StockMovementService stockMovementService;

    private Product ambientProduct;
    private Product frozenProduct;
    private LocationCode storeLoc;
    private LocationCode stockRoomLoc;
    private LocationCode inactiveLoc;

    @BeforeEach
    void setUp() {
        ambientProduct = new Product("prod-1", "SKU-001", "Coca Cola Can", "Coca Cola KH");
        ambientProduct.setTemperatureClass("AMBIENT");

        frozenProduct = new Product("prod-2", "SKU-002", "Frozen Shrimp 500g", "Frozen Shrimp KH");
        frozenProduct.setTemperatureClass("FROZEN");

        storeLoc = LocationCode.create();
        storeLoc.setId("loc-store-1");
        storeLoc.setCode("BG01-BEV-A01-L-B01-S01-P01");
        storeLoc.setStatus("ACTIVE");
        storeLoc.setTemperatureClass("AMBIENT");

        stockRoomLoc = LocationCode.create();
        stockRoomLoc.setId("loc-sr-1");
        stockRoomLoc.setCode("BG01-SR-R01-01-01");
        stockRoomLoc.setStatus("ACTIVE");
        stockRoomLoc.setTemperatureClass("AMBIENT");

        inactiveLoc = LocationCode.create();
        inactiveLoc.setId("loc-inact-1");
        inactiveLoc.setCode("BG01-DAMAGED-ZONE");
        inactiveLoc.setStatus("INACTIVE");
        inactiveLoc.setTemperatureClass("AMBIENT");
    }

    @Test
    void testReceivePositiveStock() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        when(stockOnHandRepository.findByProductAndLocationAndBatch("prod-1", "loc-sr-1", null))
                .thenReturn(Optional.empty());

        when(stockOnHandRepository.save(any(StockOnHand.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        ReceiveStockRequest req = new ReceiveStockRequest();
        req.setProductId("prod-1");
        req.setLocationId("loc-sr-1");
        req.setQty(50);
        req.setRefDoc("PO-2026-001");

        StockMovement mov = stockMovementService.receive(req);

        assertNotNull(mov);
        assertEquals(50, mov.getQty());
        assertEquals("RECEIVE", mov.getType());
        assertEquals(stockRoomLoc, mov.getToLocation());
        assertNull(mov.getFromLocation());
    }

    @Test
    void testRejectNegativeStockOnTransfer() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));

        StockOnHand sourceSoh = new StockOnHand("soh-1", ambientProduct, stockRoomLoc, null, null, 5);
        when(stockOnHandRepository.findByProductAndLocationAndBatch("prod-1", "loc-sr-1", null))
                .thenReturn(Optional.of(sourceSoh));

        TransferStockRequest req = new TransferStockRequest();
        req.setProductId("prod-1");
        req.setFromLocationId("loc-sr-1");
        req.setToLocationId("loc-store-1");
        req.setQty(20);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            stockMovementService.transfer(req);
        });

        assertTrue(ex.getMessage().contains("Insufficient stock"));
    }

    @Test
    void testRejectInactiveLocation() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-inact-1")).thenReturn(Optional.of(inactiveLoc));

        ReceiveStockRequest req = new ReceiveStockRequest();
        req.setProductId("prod-1");
        req.setLocationId("loc-inact-1");
        req.setQty(10);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            stockMovementService.receive(req);
        });

        assertTrue(ex.getMessage().contains("is not ACTIVE"));
    }

    @Test
    void testRejectWrongTemperatureClass() {
        when(productRepository.findById("prod-2")).thenReturn(Optional.of(frozenProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));

        ReceiveStockRequest req = new ReceiveStockRequest();
        req.setProductId("prod-2");
        req.setLocationId("loc-store-1");
        req.setQty(10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            stockMovementService.receive(req);
        });

        assertTrue(ex.getMessage().contains("Temperature class mismatch"));
    }

    @Test
    void testAdjustStockDelta() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));

        StockOnHand existing = new StockOnHand("soh-store", ambientProduct, storeLoc, null, null, 15);
        when(stockOnHandRepository.findByProductAndLocationAndBatch("prod-1", "loc-store-1", null))
                .thenReturn(Optional.of(existing));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        AdjustStockRequest req = new AdjustStockRequest();
        req.setProductId("prod-1");
        req.setLocationId("loc-store-1");
        req.setNewQty(20);

        StockMovement mov = stockMovementService.adjust(req);

        assertNotNull(mov);
        assertEquals(5, mov.getQty());
        assertEquals("ADJUST", mov.getType());
        assertEquals(20, existing.getQty());
    }

    @Test
    void testDamageStockWriteOff() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));

        StockOnHand existing = new StockOnHand("soh-store", ambientProduct, storeLoc, null, null, 10);
        when(stockOnHandRepository.findByProductAndLocationAndBatch("prod-1", "loc-store-1", null))
                .thenReturn(Optional.of(existing));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        DamageStockRequest req = new DamageStockRequest();
        req.setProductId("prod-1");
        req.setLocationId("loc-store-1");
        req.setQty(3);
        req.setReason("Broken bottle in aisle");

        StockMovement mov = stockMovementService.damage(req);

        assertNotNull(mov);
        assertEquals(3, mov.getQty());
        assertEquals("DAMAGE", mov.getType());
        assertEquals(7, existing.getQty());
        assertNull(mov.getToLocation());
    }
}