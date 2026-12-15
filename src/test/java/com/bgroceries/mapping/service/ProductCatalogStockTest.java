package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductCatalogStockTest {
    private final ProductRepository products = mock(ProductRepository.class);
    private final MappingService service = new MappingService(mock(ZoneRepository.class), mock(TableRepository.class),
            mock(FloorRepository.class), mock(BlockRepository.class), products, mock(SlotMappingRepository.class),
            mock(LocationCodeRepository.class), mock(StockOnHandRepository.class), mock(StockMovementService.class));

    @Test
    void catalogCreationStartsAtZeroEvenWhenPayloadContainsStock() {
        SaveProductRequest request = new SaveProductRequest();
        request.setSku("SKU-1"); request.setNameEn("Product"); request.setStockQty(100);
        when(products.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals(0, service.saveProduct(request).getStockQty());
    }

    @Test
    void staleCatalogEditCannotOverwriteReceivedQuantity() {
        Product product = new Product("p1", "SKU-1", "Product", "Product"); product.setStockQty(42);
        when(products.findForUpdateById("p1")).thenReturn(Optional.of(product));
        when(products.save(any())).thenAnswer(i -> i.getArgument(0));
        SaveProductRequest request = new SaveProductRequest();
        request.setId("p1"); request.setSku("SKU-1"); request.setNameEn("New description"); request.setStockQty(0);
        assertEquals(42, service.saveProduct(request).getStockQty());
    }
}
