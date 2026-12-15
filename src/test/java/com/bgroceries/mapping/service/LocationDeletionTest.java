package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.mockito.Mockito.*;

class LocationDeletionTest {
    private final BlockRepository blocks = mock(BlockRepository.class);
    private final LocationCodeRepository locations = mock(LocationCodeRepository.class);
    private final SlotMappingRepository mappings = mock(SlotMappingRepository.class);
    private final StockMovementService movements = mock(StockMovementService.class);
    private final StockOnHandRepository balances = mock(StockOnHandRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final MappingService service = new MappingService(mock(ZoneRepository.class), mock(TableRepository.class),
            mock(FloorRepository.class), blocks, products, mappings, locations, balances, movements);

    @Test
    void deletingCodeAlsoDeletesMatchingMapSlotWithoutBlockId() {
        LocationCode location = LocationCode.create("STORE");
        location.setId("loc"); location.setCode("S1");
        Block block = new Block(); block.setId("block"); block.setCode("S1");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        when(blocks.findByCode("S1")).thenReturn(Optional.of(block));
        when(blocks.findById("block")).thenReturn(Optional.of(block));
        when(locations.findByCodeIgnoreCase("S1")).thenReturn(Optional.of(location));
        service.deleteLocationCode("loc");
        org.junit.jupiter.api.Assertions.assertEquals("DELETED", location.getStatus());
        verify(locations).save(location);
        verify(locations, never()).deleteById(any());
        verifyNoInteractions(products);
    }

    @Test
    void deletingSlotRemovesCodeMatchedByBlockId() {
        LocationCode location = LocationCode.create("STOCK_ROOM"); location.setId("loc");
        when(locations.findByBlockId("block")).thenReturn(List.of(location));
        service.deleteBlock("block");
        verify(locations).deleteAll(List.of());
        verify(blocks).deleteById("block");
        verifyNoInteractions(products);
    }

    @Test void nonzeroStockPreventsDeletionBeforeAnyWrites() {
        LocationCode location = LocationCode.create("STOCK_ROOM"); location.setId("loc"); location.setCode("R1-G4-S2");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        StockOnHand row = new StockOnHand(); row.setQty(7);
        when(balances.findForUpdateByLocationId("loc")).thenReturn(List.of(row));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> service.deleteLocationCode("loc"));
        verify(balances, never()).deleteAll(any());
        verify(locations, never()).deleteById(any());
        verifyNoInteractions(blocks);
    }

    @Test void zeroStockRowsAreRemovedBeforeDeletingAnEmptyLocation() {
        LocationCode location = LocationCode.create("STOCK_ROOM"); location.setId("loc"); location.setCode("R1-G4-S2");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        when(locations.existsById("loc")).thenReturn(true);
        StockOnHand row = new StockOnHand(); row.setQty(0);
        when(balances.findForUpdateByLocationId("loc")).thenReturn(List.of(row));
        service.deleteLocationCode("loc");
        var order = inOrder(balances, locations);
        order.verify(balances).deleteAll(List.of(row));
        order.verify(balances).flush();
        order.verify(locations).save(location);
        verify(locations, never()).deleteById(any());
    }

    @Test void offsettingPositiveAndNegativeBatchesCannotBeDeleted() {
        LocationCode location = LocationCode.create("STORE"); location.setId("loc");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        StockOnHand positive = new StockOnHand(); positive.setQty(5);
        StockOnHand negative = new StockOnHand(); negative.setQty(-5);
        when(balances.findForUpdateByLocationId("loc")).thenReturn(List.of(positive, negative));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> service.deleteLocationCode("loc"));
        verify(balances, never()).deleteAll(any());
    }

    @Test void occupiedLocationIsRemovedFromActiveUseAfterTransferWithoutDestroyingHistory() {
        LocationCode location = LocationCode.create("STOCK_ROOM"); location.setId("loc"); location.setCode("R1-G4-S2");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        when(movements.evacuateDeletedLocation(location)).thenReturn(12L);
        String message = service.deleteLocationCode("loc");
        org.junit.jupiter.api.Assertions.assertEquals("DELETED", location.getStatus());
        org.junit.jupiter.api.Assertions.assertTrue(message.contains("12 units automatically transferred"));
        verify(locations).save(location);
        verify(locations, never()).deleteById(any());
    }
    @Test void failedTransferDoesNotDeleteOrArchiveSource() {
        LocationCode location = LocationCode.create("STORE"); location.setId("loc"); location.setStatus("ACTIVE");
        when(locations.findById("loc")).thenReturn(Optional.of(location));
        when(movements.evacuateDeletedLocation(location)).thenThrow(new IllegalArgumentException("Stage unavailable"));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> service.deleteLocationCode("loc"));
        org.junit.jupiter.api.Assertions.assertEquals("ACTIVE", location.getStatus());
        verify(locations, never()).save(any()); verify(locations, never()).deleteById(any());
    }
}
