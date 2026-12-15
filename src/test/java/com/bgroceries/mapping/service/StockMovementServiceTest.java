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

    @Test void deductIssuesOnlySelectedLocationStockAcrossBatches() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
        StockOnHand first = new StockOnHand("soh-1", ambientProduct, storeLoc, "B1", null, 2);
        StockOnHand second = new StockOnHand("soh-2", ambientProduct, storeLoc, "B2", null, 3);
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-store-1", null)).thenReturn(Optional.empty());
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-store-1"))
                .thenReturn(java.util.List.of(first, second));
        when(stockMovementRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        DamageStockRequest req = new DamageStockRequest(); req.setProductId("prod-1"); req.setLocationId("loc-store-1"); req.setQty(4);
        StockMovement movement = stockMovementService.deduct(req);
        assertEquals("ISSUE", movement.getType()); assertEquals(4, movement.getQty());
        assertEquals(1, first.getQty() + second.getQty()); assertSame(storeLoc, movement.getFromLocation()); assertNull(movement.getToLocation());
    }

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
        lenient().when(productRepository.findForUpdateById(anyString())).thenAnswer(i -> productRepository.findById(i.getArgument(0)));
        ambientProduct = new Product("prod-1", "SKU-001", "Coca Cola Can", "Coca Cola KH");
        ambientProduct.setTemperatureClass("AMBIENT");

        frozenProduct = new Product("prod-2", "SKU-002", "Frozen Shrimp 500g", "Frozen Shrimp KH");
        frozenProduct.setTemperatureClass("FROZEN");

        storeLoc = LocationCode.create();
        storeLoc.setId("loc-store-1");
        storeLoc.setCode("BG01-BEV-A01-L-B01-S01-P01");
        storeLoc.setStatus("ACTIVE");
        storeLoc.setTemperatureClass("AMBIENT");

        stockRoomLoc = LocationCode.create("STOCK_ROOM");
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
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-sr-1", null))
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
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-sr-1"))
                .thenReturn(java.util.List.of(sourceSoh));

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
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-store-1", null))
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
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-store-1", null))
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

    private TransferStockRequest transferRequest(int qty, String batch) {
        TransferStockRequest req = new TransferStockRequest();
        req.setProductId("prod-1"); req.setFromLocationId("loc-sr-1"); req.setToLocationId("loc-store-1");
        req.setQty(qty); req.setBatchNo(batch); req.setRefDoc("TRF-test");
        return req;
    }

    private void prepareTransfer() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
    }

    @Test
    void transferPreservesBatchesExpiryAndTotalQuantity() {
        prepareTransfer();
        StockOnHand a = new StockOnHand("a", ambientProduct, stockRoomLoc, "LOT-A", "2026-11-01", 5);
        StockOnHand b = new StockOnHand("b", ambientProduct, stockRoomLoc, "LOT-B", "2026-12-01", 10);
        StockOnHand targetA = new StockOnHand("ta", ambientProduct, storeLoc, "LOT-A", "2026-11-01", 2);
        StockOnHand targetB = new StockOnHand("tb", ambientProduct, storeLoc, "LOT-B", "2026-12-01", 0);
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-sr-1"))
                .thenReturn(java.util.List.of(b, a));
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-store-1", "LOT-A")).thenReturn(Optional.of(targetA));
        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-store-1", "LOT-B")).thenReturn(Optional.of(targetB));
        when(stockMovementRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        stockMovementService.transfer(transferRequest(8, null));
        assertEquals(0, a.getQty()); assertEquals(7, b.getQty());
        assertEquals(7, targetA.getQty()); assertEquals(3, targetB.getQty());
        assertEquals(17, a.getQty() + b.getQty() + targetA.getQty() + targetB.getQty());
        var ledger = org.mockito.ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository, times(2)).save(ledger.capture());
        assertEquals("LOT-A", ledger.getAllValues().get(0).getBatchNo());
        assertEquals("2026-11-01", ledger.getAllValues().get(0).getExpiryDate());
        assertEquals(8, ledger.getAllValues().stream().mapToInt(StockMovement::getQty).sum());
    }

    @Test
    void selectedBatchCannotBorrowAnotherBatch() {
        prepareTransfer();
        StockOnHand a = new StockOnHand("a", ambientProduct, stockRoomLoc, "A", null, 2);
        StockOnHand b = new StockOnHand("b", ambientProduct, stockRoomLoc, "B", null, 100);
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-sr-1")).thenReturn(java.util.List.of(a,b));
        assertThrows(IllegalStateException.class, () -> stockMovementService.transfer(transferRequest(3,"A")));
        assertEquals(2,a.getQty()); assertEquals(100,b.getQty());
        verify(stockOnHandRepository,never()).save(any()); verify(stockMovementRepository,never()).save(any());
    }

    @Test
    void sameLocationIsRejectedEvenWithDifferentIdentifiers() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        TransferStockRequest req = transferRequest(1,null); req.setToLocationId("loc-sr-1");
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transfer(req));
        verify(stockOnHandRepository,never()).save(any());
    }

    @Test
    void repeatedTransferReferenceDoesNotDeductTwice() {
        prepareTransfer();
        StockMovement previous = new StockMovement("mov",ambientProduct,stockRoomLoc,storeLoc,4,"TRANSFER","TRF-test","test","staff");
        when(stockMovementRepository.findByRefDocAndType("TRF-test","TRANSFER")).thenReturn(java.util.List.of(previous));
        assertSame(previous,stockMovementService.transfer(transferRequest(4,null)));
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transfer(transferRequest(5,null)));
        verify(stockOnHandRepository,never()).save(any()); verify(stockMovementRepository,never()).save(any());
    }

    @Test
    void receiptRetryDoesNotAddQuantityTwice() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        StockMovement previous = new StockMovement("mov",ambientProduct,null,stockRoomLoc,4,"RECEIVE","GRN-test","test","staff");
        when(stockMovementRepository.findByRefDocAndType("GRN-test","RECEIVE")).thenReturn(java.util.List.of(previous));
        ReceiveStockRequest req = new ReceiveStockRequest(); req.setProductId("prod-1"); req.setLocationId("loc-sr-1");
        req.setQty(4); req.setRefDoc("GRN-test");
        assertSame(previous,stockMovementService.receive(req));
        verify(stockOnHandRepository,never()).save(any());
    }

    @Test
    void receivingCannotSkipWarehouse() {
        stockRoomLoc.setId("loc-sr-1");
        stockRoomLoc.setCode("RECEIVING-STAGE");
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transfer(transferRequest(1, null)));
        verify(stockOnHandRepository, never()).save(any());
    }

    @Test
    void warehouseCannotSkipStockRoom() {
        stockRoomLoc.setArea("WAREHOUSE");
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transfer(transferRequest(1, null)));
        verify(stockOnHandRepository, never()).save(any());
    }

    @Test
    void batchRejectsDuplicateProductsBeforeAnyWrite() {
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transferBatch(java.util.List.of(transferRequest(1, null), transferRequest(2, null))));
        verifyNoInteractions(stockOnHandRepository, stockMovementRepository);
    }

    @Test
    void batchRejectsMixedRoutesBeforeAnyWrite() {
        TransferStockRequest second = transferRequest(1, null);
        second.setProductId("prod-2"); second.setToLocationId("another-destination");
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.transferBatch(java.util.List.of(transferRequest(1, null), second)));
        verifyNoInteractions(stockOnHandRepository, stockMovementRepository);
    }

    private DamageStockRequest batchRequest(String product, int qty) {
        var request = new DamageStockRequest(); request.setProductId(product); request.setLocationId("loc-store-1"); request.setQty(qty); request.setRefDoc("DED-BATCH-TEST"); return request;
    }

    @Test void batchDeductionChecksEveryProductBeforeAnyWrite() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(productRepository.findById("prod-2")).thenReturn(Optional.of(frozenProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
        var first = new StockOnHand("s1", ambientProduct, storeLoc, null, null, 5);
        var second = new StockOnHand("s2", frozenProduct, storeLoc, null, null, 1);
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-store-1")).thenReturn(java.util.List.of(first));
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-2", "loc-store-1")).thenReturn(java.util.List.of(second));
        assertThrows(IllegalArgumentException.class, () -> stockMovementService.deductBatch(java.util.List.of(batchRequest("prod-1", 3), batchRequest("prod-2", 2)), false));
        verify(stockMovementRepository, never()).save(any()); verify(stockOnHandRepository, never()).save(any());
        assertEquals(5, first.getQty()); assertEquals(1, second.getQty());
    }

    @Test void batchDeductionSavesAllProductsAndRetryDoesNotDeductAgain() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(ambientProduct));
        when(productRepository.findById("prod-2")).thenReturn(Optional.of(frozenProduct));
        when(locationCodeRepository.findById("loc-store-1")).thenReturn(Optional.of(storeLoc));
        var first = new StockOnHand("s1", ambientProduct, storeLoc, null, null, 5);
        var second = new StockOnHand("s2", frozenProduct, storeLoc, null, null, 7);
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-1", "loc-store-1")).thenReturn(java.util.List.of(first));
        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-2", "loc-store-1")).thenReturn(java.util.List.of(second));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = java.util.List.of(batchRequest("prod-1", 3), batchRequest("prod-2", 2));
        var result = stockMovementService.deductBatch(request, false);
        assertEquals(2, result.size()); assertEquals(2, first.getQty()); assertEquals(5, second.getQty());
        assertTrue(result.stream().allMatch(row -> "ISSUE".equals(row.getType()) && "DED-BATCH-TEST".equals(row.getRefDoc())));
        when(stockMovementRepository.findByRefDoc("DED-BATCH-TEST")).thenReturn(result);
        assertEquals(result, stockMovementService.deductBatch(request, false));
        verify(stockMovementRepository, times(2)).save(any()); assertEquals(2, first.getQty()); assertEquals(5, second.getQty());
    }
}
