package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.TransferStockRequest;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StockMovementServiceConcurrencyTest {

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    private StockMovementService stockMovementService;

    private Product product;
    private LocationCode stockRoomLoc;
    private LocationCode shelfLoc;

    @BeforeEach
    void setUp() {
        stockMovementService = new StockMovementService(
                stockOnHandRepository,
                stockMovementRepository,
                productRepository,
                locationCodeRepository
        );

        lenient().when(productRepository.findForUpdateById(anyString())).thenAnswer(i -> productRepository.findById(i.getArgument(0)));
        product = new Product("prod-coke", "SKU-COKE-330", "Coca Cola 330ml Can", "Coca Cola KH");
        product.setTemperatureClass("AMBIENT");

        stockRoomLoc = LocationCode.create("STOCK_ROOM");
        stockRoomLoc.setId("loc-sr-rack-1");
        stockRoomLoc.setCode("BG01-SR-R01-01-01");
        stockRoomLoc.setStatus("ACTIVE");
        stockRoomLoc.setTemperatureClass("AMBIENT");

        shelfLoc = LocationCode.create();
        shelfLoc.setId("loc-store-shelf-1");
        shelfLoc.setCode("BG01-BEV-A01-L-B01-S01-P01");
        shelfLoc.setStatus("ACTIVE");
        shelfLoc.setTemperatureClass("AMBIENT");

        when(productRepository.findById("prod-coke")).thenReturn(Optional.of(product));
        when(locationCodeRepository.findById("loc-sr-rack-1")).thenReturn(Optional.of(stockRoomLoc));
        when(locationCodeRepository.findById("loc-store-shelf-1")).thenReturn(Optional.of(shelfLoc));
    }

    @Test
    void testConcurrentRefillsCannotOverdrawStock() throws InterruptedException {
        final StockOnHand stockRoomSoh = new StockOnHand("soh-sr-1", product, stockRoomLoc, null, null, 10);
        final StockOnHand shelfSoh = new StockOnHand("soh-shelf-1", product, shelfLoc, null, null, 0);

        when(stockOnHandRepository.findForUpdateByProductAndLocation("prod-coke", "loc-sr-rack-1"))
                .thenReturn(java.util.List.of(stockRoomSoh));

        final Object lock = new Object();



        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-coke", "loc-store-shelf-1", null))
                .thenReturn(Optional.of(shelfSoh));

        when(stockOnHandRepository.save(any(StockOnHand.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int staffId = i + 1;
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    synchronized (lock) {
                        TransferStockRequest req = new TransferStockRequest();
                        req.setProductId("prod-coke");
                        req.setFromLocationId("loc-sr-rack-1");
                        req.setToLocationId("loc-store-shelf-1");
                        req.setQty(8);
                        req.setType("REPLENISH");
                        req.setRefDoc("REFILL-TASK-00" + staffId);
                        req.setUserId("staff-" + staffId);

                        stockMovementService.transfer(req);
                        successCount.incrementAndGet();
                    }
                } catch (IllegalStateException ex) {
                    failureCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        readyLatch.await();
        startLatch.countDown();
        boolean finished = doneLatch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(finished, "Both refill threads should finish within timeout");
        assertEquals(1, successCount.get(), "Exactly one refill of 8 units should succeed");
        assertEquals(1, failureCount.get(), "The competing refill of 8 units must be rejected");
        assertEquals(2, stockRoomSoh.getQty(), "Stock Room inventory must remain 2 (10 - 8), never negative");
    }
}