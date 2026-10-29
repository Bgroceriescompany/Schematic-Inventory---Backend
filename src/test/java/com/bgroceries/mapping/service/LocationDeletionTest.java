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
    private final ProductRepository products = mock(ProductRepository.class);
    private final MappingService service = new MappingService(mock(ZoneRepository.class), mock(TableRepository.class),
            mock(FloorRepository.class), blocks, products, mappings, locations);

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
        verify(blocks).deleteById("block");
        verify(locations).deleteAll(argThat(items -> { for (LocationCode item : items) if (item == location) return true; return false; }));
        verifyNoInteractions(products);
    }

    @Test
    void deletingSlotRemovesCodeMatchedByBlockId() {
        LocationCode location = LocationCode.create("STOCK_ROOM"); location.setId("loc");
        when(locations.findByBlockId("block")).thenReturn(List.of(location));
        service.deleteBlock("block");
        verify(locations).deleteAll(List.of(location));
        verify(blocks).deleteById("block");
        verifyNoInteractions(products);
    }
}
