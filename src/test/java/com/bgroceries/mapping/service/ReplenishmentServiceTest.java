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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReplenishmentServiceTest {

    @Mock
    private ReplenishmentTaskRepository replenishmentTaskRepository;

    @Mock
    private PlanogramAssignmentRepository planogramAssignmentRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private StockMovementService stockMovementService;

    @Mock
    private RefillLogRepository refillLogRepository;

    @InjectMocks
    private ReplenishmentService replenishmentService;

    private Product product;
    private LocationCode shelfLoc;
    private LocationCode stockRoomLoc1;
    private LocationCode stockRoomLoc2;
    private PlanogramAssignment assignment;

    @BeforeEach
    void setUp() {
        product = new Product("prod-1", "SKU-BEV-01", "Milk 1L", "Milk 1L KH");
        product.setTemperatureClass("CHILLED");

        shelfLoc = LocationCode.create();
        shelfLoc.setId("loc-shelf");
        shelfLoc.setCode("BG01-DAIRY-A01-L-B01-S01-P01");
        shelfLoc.setArea("STORE");
        shelfLoc.setStatus("ACTIVE");

        stockRoomLoc1 = LocationCode.create();
        stockRoomLoc1.setId("loc-sr-1");
        stockRoomLoc1.setCode("BG01-SR-R01-01-01");
        stockRoomLoc1.setArea("STOCK_ROOM");
        stockRoomLoc1.setStatus("ACTIVE");

        stockRoomLoc2 = LocationCode.create();
        stockRoomLoc2.setId("loc-sr-2");
        stockRoomLoc2.setCode("BG01-SR-R02-01-01");
        stockRoomLoc2.setArea("STOCK_ROOM");
        stockRoomLoc2.setStatus("ACTIVE");

        assignment = new PlanogramAssignment("pga-1", shelfLoc, product, 2, 5, 20, true, LocalDateTime.now().minusDays(5), null);
    }

    @Test
    void testGetSuggestionsFefoOrdering() {
        when(planogramAssignmentRepository.findAllActiveStoreAssignments(any()))
                .thenReturn(List.of(assignment));

        // Shelf has 2 units (min is 5, max is 20 -> deficit 18 needed)
        StockOnHand shelfSoh = new StockOnHand("soh-shelf", product, shelfLoc, null, null, 2);
        when(stockOnHandRepository.findByProductAndLocation("prod-1", "loc-shelf"))
                .thenReturn(List.of(shelfSoh));

        // Stock room has 2 batches: batchB expires in 2026-11, batchA expires earlier in 2026-10
        StockOnHand srBatchB = new StockOnHand("soh-sr-2", product, stockRoomLoc2, "BATCH-B", "2026-11-20", 30);
        StockOnHand srBatchA = new StockOnHand("soh-sr-1", product, stockRoomLoc1, "BATCH-A", "2026-10-25", 15);

        when(stockOnHandRepository.findByProductId("prod-1"))
                .thenReturn(List.of(srBatchB, srBatchA));

        List<ReplenishSuggestionDto> suggestions = replenishmentService.getSuggestions();

        assertNotNull(suggestions);
        assertEquals(1, suggestions.size());
        ReplenishSuggestionDto sug = suggestions.get(0);
        assertEquals(2, sug.getCurrentShelfQty());
        assertEquals(5, sug.getMinQty());
        assertEquals(20, sug.getMaxQty());
        assertEquals(18, sug.getSuggestedQty()); // up to max_qty (20 - 2 = 18)
        assertEquals("loc-sr-1", sug.getSourceLocationId()); // Oldest expiry batch (2026-10-25) chosen first!
        assertEquals("BATCH-A", sug.getBatchNo());
        assertEquals("2026-10-25", sug.getExpiryDate());
    }

    @Test
    void testCreateTaskAndStart() {
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(product));
        when(locationCodeRepository.findById("loc-shelf")).thenReturn(Optional.of(shelfLoc));
        when(locationCodeRepository.findById("loc-sr-1")).thenReturn(Optional.of(stockRoomLoc1));

        when(replenishmentTaskRepository.save(any(ReplenishmentTask.class))).thenAnswer(i -> {
            ReplenishmentTask t = i.getArgument(0);
            t.setId("task-001");
            return t;
        });

        CreateReplenishTaskRequest req = new CreateReplenishTaskRequest();
        req.setProductId("prod-1");
        req.setShelfLocationId("loc-shelf");
        req.setSourceLocationId("loc-sr-1");
        req.setSuggestedQty(10);
        req.setRequestedQty(10);

        ReplenishmentTaskDto taskDto = replenishmentService.createTask(req);
        assertNotNull(taskDto);
        assertEquals(ReplenishmentStatus.OPEN, taskDto.getStatus());

        // Start task
        ReplenishmentTask task = new ReplenishmentTask();
        task.setId("task-001");
        task.setProduct(product);
        task.setShelfLocation(shelfLoc);
        task.setSourceLocation(stockRoomLoc1);
        task.setStatus(ReplenishmentStatus.OPEN);

        when(replenishmentTaskRepository.findById("task-001")).thenReturn(Optional.of(task));

        ReplenishmentTaskDto startedDto = replenishmentService.startTask("task-001", "Sokheng Staff");
        assertEquals(ReplenishmentStatus.IN_PROGRESS, startedDto.getStatus());
        assertEquals("Sokheng Staff", startedDto.getAssignedTo());
    }

    @Test
    void testCompleteTaskRequiresBothScans() {
        ReplenishmentTask task = new ReplenishmentTask();
        task.setId("task-002");
        task.setProduct(product);
        task.setShelfLocation(shelfLoc);
        task.setSourceLocation(stockRoomLoc1);
        task.setStatus(ReplenishmentStatus.IN_PROGRESS);
        task.setSourceRackScanned(true); // rack scanned
        task.setShelfLabelScanned(false); // shelf NOT yet scanned

        when(replenishmentTaskRepository.findById("task-002")).thenReturn(Optional.of(task));

        // Attempt completion with shelf unscanned -> MUST FAIL
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            replenishmentService.completeTask("task-002", null);
        });

        assertTrue(ex.getMessage().contains("Shelf label has NOT been scanned"));
    }

    @Test
    void testCompleteTaskSuccessWhenBothScanned() {
        ReplenishmentTask task = new ReplenishmentTask();
        task.setId("task-003");
        task.setProduct(product);
        task.setShelfLocation(shelfLoc);
        task.setSourceLocation(stockRoomLoc1);
        task.setRequestedQty(15);
        task.setStatus(ReplenishmentStatus.IN_PROGRESS);
        task.setSourceRackScanned(true);
        task.setShelfLabelScanned(true);

        when(replenishmentTaskRepository.findById("task-003")).thenReturn(Optional.of(task));

        StockMovement mov = new StockMovement();
        mov.setId("mov-rep-1");
        mov.setType("REPLENISH");
        when(stockMovementService.transfer(any(TransferStockRequest.class))).thenReturn(mov);
        when(replenishmentTaskRepository.save(any(ReplenishmentTask.class))).thenAnswer(i -> i.getArgument(0));
        when(refillLogRepository.save(any(RefillLog.class))).thenAnswer(i -> {
            RefillLog l = i.getArgument(0);
            if (l.getId() == null) l.setId("refill-test-1");
            return l;
        });


        CompleteReplenishTaskRequest compReq = new CompleteReplenishTaskRequest();
        compReq.setConfirmedQty(15);
        compReq.setOperator("Sokheng");

        ReplenishmentTaskDto doneDto = replenishmentService.completeTask("task-003", compReq);

        assertNotNull(doneDto);
        assertEquals(ReplenishmentStatus.DONE, doneDto.getStatus());
        assertEquals(15, doneDto.getConfirmedQty());
        assertEquals("mov-rep-1", doneDto.getMovementId());

        // Verify movement transfer was called with REPLENISH reason
        verify(stockMovementService).transfer(argThat(r -> 
            r.getType().equals("REPLENISH") && r.getQty() == 15 && r.getFromLocationId().equals("loc-sr-1")
        ));
    }
}
