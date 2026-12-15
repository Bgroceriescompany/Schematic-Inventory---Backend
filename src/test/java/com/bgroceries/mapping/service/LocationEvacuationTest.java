package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

class LocationEvacuationTest {
    @Test void everyProductAndEveryBatchIsTransferredInFull() {
        var balances = mock(StockOnHandRepository.class);
        var ledger = mock(StockMovementRepository.class);
        var locations = mock(LocationCodeRepository.class);
        var service = new StockMovementService(balances, ledger, mock(ProductRepository.class), locations);
        var source = LocationCode.create("WAREHOUSE"); source.setId("source"); source.setCode("WH-1");
        var stage = LocationCode.create("STOCK_ROOM"); stage.setId("loc-staging-rcv"); stage.setCode("RECEIVING-STAGE"); stage.setStatus("ACTIVE");
        var coffee = new Product("coffee", "C", "Coffee", "Coffee");
        var tea = new Product("tea", "T", "Tea", "Tea");
        var rows = List.of(new StockOnHand("1", coffee, source, "A", "2027-01-01", 12),
                new StockOnHand("2", coffee, source, "B", "2027-02-01", 8),
                new StockOnHand("3", tea, source, null, null, 5));
        when(balances.findForUpdateByLocationId("source")).thenReturn(rows);
        when(locations.findById("loc-staging-rcv")).thenReturn(Optional.of(stage));
        assertEquals(25, service.evacuateDeletedLocation(source));
        assertTrue(rows.stream().allMatch(row -> row.getQty() == 0));
        var saved = org.mockito.ArgumentCaptor.forClass(StockOnHand.class);
        verify(balances, times(6)).save(saved.capture());
        assertEquals(25, saved.getAllValues().stream().filter(row -> row.getLocation() == stage).mapToInt(StockOnHand::getQty).sum());
        var audit = org.mockito.ArgumentCaptor.forClass(StockMovement.class);
        verify(ledger, times(3)).save(audit.capture());
        assertEquals(25, audit.getAllValues().stream().mapToInt(StockMovement::getQty).sum());
        assertTrue(audit.getAllValues().stream().allMatch(row -> row.getFromLocation() == source && row.getToLocation() == stage));
    }

    @Test void transferPreservesQuantityBatchExpiryAndWritesAuditMovement() {
        var balances = mock(StockOnHandRepository.class);
        var ledger = mock(StockMovementRepository.class);
        var locations = mock(LocationCodeRepository.class);
        var service = new StockMovementService(balances, ledger, mock(ProductRepository.class), locations);
        var source = LocationCode.create("STOCK_ROOM"); source.setId("source"); source.setCode("R1-G4-S2");
        var stage = LocationCode.create("STOCK_ROOM"); stage.setId("loc-staging-rcv"); stage.setCode("RECEIVING-STAGE"); stage.setStatus("ACTIVE");
        var product = new Product("p", "SKU", "Coffee", "Coffee");
        var from = new StockOnHand("a", product, source, "BATCH", "2027-01-01", 12);
        var to = new StockOnHand("b", product, stage, "BATCH", "2027-01-01", 3);
        when(balances.findForUpdateByLocationId("source")).thenReturn(List.of(from));
        when(locations.findById("loc-staging-rcv")).thenReturn(Optional.of(stage));
        when(balances.findForUpdateByProductAndLocationAndBatch("p", "loc-staging-rcv", "BATCH")).thenReturn(Optional.of(to));
        assertEquals(12, service.evacuateDeletedLocation(source));
        assertEquals(0, from.getQty()); assertEquals(15, to.getQty());
        verify(ledger).save(argThat(row -> row.getQty() == 12 && "BATCH".equals(row.getBatchNo())
                && "2027-01-01".equals(row.getExpiryDate()) && row.getFromLocation() == source
                && row.getToLocation() == stage && row.getReason().contains("automatically transferred")));
    }
}
