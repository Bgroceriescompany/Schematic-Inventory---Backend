package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StockSaleServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleIdempotencyLockRepository saleIdempotencyLockRepository;

    @InjectMocks
    private StockSaleService stockSaleService;

    private Product milk;
    private LocationCode shelfA;
    private LocationCode shelfB;

    @BeforeEach
    void setUp() {
        milk = new Product();
        milk.setId("prod-milk-1");
        milk.setSku("MILK-001");
        milk.setNameEn("Fresh Whole Milk 1L");
        milk.setTemperatureClass("CHILLED");

        shelfA = LocationCode.create();
        shelfA.setId("loc-shelf-a");
        shelfA.setCode("GRC-01-A");
        shelfA.setCanonicalCode("BG01-GRC-GOND-A-B01-A");
        shelfA.setArea("STORE");
        shelfA.setWalkingSequence(10);

        shelfB = LocationCode.create();
        shelfB.setId("loc-shelf-b");
        shelfB.setCode("GRC-01-B");
        shelfB.setCanonicalCode("BG01-GRC-GOND-A-B01-B");
        shelfB.setArea("STORE");
        shelfB.setWalkingSequence(20);
    }

    @Test
    void testSaleFefoOldestExpiryPickedFirst() {
        StockOnHand batch1 = new StockOnHand();
        batch1.setId("soh-1");
        batch1.setProduct(milk);
        batch1.setLocation(shelfA);
        batch1.setQty(5);
        batch1.setBatchNo("BATCH-MAR");
        batch1.setExpiryDate("2026-03-01");

        StockOnHand batch2 = new StockOnHand();
        batch2.setId("soh-2");
        batch2.setProduct(milk);
        batch2.setLocation(shelfB);
        batch2.setQty(10);
        batch2.setBatchNo("BATCH-MAY");
        batch2.setExpiryDate("2026-05-01");

        when(stockMovementRepository.findByRefDocAndType("ORDER-101", "SALE")).thenReturn(Collections.emptyList());
        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.of(milk));
        when(stockOnHandRepository.findByProductId("prod-milk-1")).thenReturn(Arrays.asList(batch2, batch1));

        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-milk-1", "loc-shelf-a", "BATCH-MAR"))
                .thenReturn(Optional.of(batch1));
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-milk-1", "loc-shelf-b", "BATCH-MAY"))
                .thenReturn(Optional.of(batch2));

        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleStockRequest req = new SaleStockRequest();
        req.setRefDoc("ORDER-101");
        SaleOrderItemDto item = new SaleOrderItemDto();
        item.setSku("MILK-001");
        item.setQty(7);
        req.setItems(Collections.singletonList(item));

        SaleOrderResponse res = stockSaleService.processSale(req);

        assertNotNull(res);
        assertFalse(res.isIdempotentReplay());
        assertEquals("COMPLETED", res.getStatus());
        assertEquals(7, res.getTotalQty());

        assertEquals(2, res.getPickList().size());
        assertEquals("BATCH-MAR", res.getPickList().get(0).getBatchNo());
        assertEquals(5, res.getPickList().get(0).getPickQty());

        assertEquals("BATCH-MAY", res.getPickList().get(1).getBatchNo());
        assertEquals(2, res.getPickList().get(1).getPickQty());

        assertEquals(0, batch1.getQty());
        assertEquals(8, batch2.getQty());
    }

    @Test
    void testSaleIdempotencyReplayDoesNotDoubleDeduct() {
        StockMovement existingMovement = new StockMovement();
        existingMovement.setId("mv-existing");
        existingMovement.setRefDoc("ORDER-REPEAT");
        existingMovement.setType("SALE");
        existingMovement.setQty(3);
        existingMovement.setProduct(milk);
        existingMovement.setFromLocation(shelfA);

        when(stockMovementRepository.findByRefDocAndType("ORDER-REPEAT", "SALE"))
                .thenReturn(Collections.singletonList(existingMovement));

        SaleStockRequest req = new SaleStockRequest();
        req.setRefDoc("ORDER-REPEAT");
        SaleOrderItemDto item = new SaleOrderItemDto();
        item.setSku("MILK-001");
        item.setQty(3);
        req.setItems(Collections.singletonList(item));

        SaleOrderResponse res = stockSaleService.processSale(req);

        assertNotNull(res);
        assertTrue(res.isIdempotentReplay());
        assertEquals("COMPLETED", res.getStatus());
        assertEquals(3, res.getTotalQty());
        verify(stockOnHandRepository, never()).save(any());
    }

    @Test
    void testSaleRejectsInsufficientStockAndPreventsNegativeStock() {
        StockOnHand batch1 = new StockOnHand();
        batch1.setId("soh-1");
        batch1.setProduct(milk);
        batch1.setLocation(shelfA);
        batch1.setQty(2); // Only 2 in stock
        batch1.setBatchNo("BATCH-MAR");
        batch1.setExpiryDate("2026-03-01");

        when(stockMovementRepository.findByRefDocAndType("ORDER-DEFICIT", "SALE")).thenReturn(Collections.emptyList());
        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.of(milk));
        when(stockOnHandRepository.findByProductId("prod-milk-1")).thenReturn(Collections.singletonList(batch1));

        SaleStockRequest req = new SaleStockRequest();
        req.setRefDoc("ORDER-DEFICIT");
        SaleOrderItemDto item = new SaleOrderItemDto();
        item.setSku("MILK-001");
        item.setQty(10); // Requests 10
        req.setItems(Collections.singletonList(item));

        // Must reject and never allow negative stock
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> stockSaleService.processSale(req));
        assertTrue(ex.getMessage().contains("Insufficient shelf stock"));
        assertEquals(2, batch1.getQty()); // Stock uncorrupted
    }

    @Test
    void testSaleConcurrentIdempotencyLockReplaysWhenClaimFails() {
        StockMovement existingMovement = new StockMovement();
        existingMovement.setId("mv-concurrent");
        existingMovement.setRefDoc("ORDER-RACE");
        existingMovement.setType("SALE");
        existingMovement.setQty(4);
        existingMovement.setProduct(milk);
        existingMovement.setFromLocation(shelfA);

        // 1st check returns empty (simulating concurrent race)
        when(stockMovementRepository.findByRefDocAndType("ORDER-RACE", "SALE"))
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.singletonList(existingMovement)); // 2nd check after lock exception returns movement

        // Idempotency lock throws DataIntegrityViolationException (another instance just inserted it)
        when(saleIdempotencyLockRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("Duplicate key violation"));

        SaleStockRequest req = new SaleStockRequest();
        req.setRefDoc("ORDER-RACE");
        SaleOrderItemDto item = new SaleOrderItemDto();
        item.setSku("MILK-001");
        item.setQty(4);
        req.setItems(Collections.singletonList(item));

        SaleOrderResponse res = stockSaleService.processSale(req);

        assertNotNull(res);
        assertTrue(res.isIdempotentReplay());
        assertEquals(4, res.getTotalQty());
    }
}
