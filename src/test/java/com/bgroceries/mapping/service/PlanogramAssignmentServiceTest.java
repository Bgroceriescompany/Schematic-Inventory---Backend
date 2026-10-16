package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.PlanogramAssignment;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.PlanogramAssignmentRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlanogramAssignmentServiceTest {

    @Mock
    private PlanogramAssignmentRepository planogramAssignmentRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @InjectMocks
    private PlanogramAssignmentService planogramAssignmentService;

    private Product prod1;
    private Product prod2;
    private LocationCode storeLoc1;
    private LocationCode storeLoc2;
    private LocationCode stockRoomLoc;

    @BeforeEach
    void setUp() {
        prod1 = new Product("p1", "SKU-001", "Coca Cola 330ml", "Coca Cola KH");
        prod2 = new Product("p2", "SKU-002", "Pepsi 330ml", "Pepsi KH");

        storeLoc1 = LocationCode.create();
        storeLoc1.setId("loc1");
        storeLoc1.setCode("BG01-BEV-A01-L-B01-S01-P01");
        storeLoc1.setArea("STORE");
        storeLoc1.setZone("BEV");
        storeLoc1.setAisle("A01");
        storeLoc1.setBay("B01");
        storeLoc1.setShelf("S01");
        storeLoc1.setPosition("P01");
        storeLoc1.setStatus("ACTIVE");

        storeLoc2 = LocationCode.create();
        storeLoc2.setId("loc2");
        storeLoc2.setCode("BG01-BEV-A01-L-B01-S02-P01");
        storeLoc2.setArea("STORE");
        storeLoc2.setZone("BEV");
        storeLoc2.setAisle("A01");
        storeLoc2.setBay("B01");
        storeLoc2.setShelf("S02");
        storeLoc2.setPosition("P01");
        storeLoc2.setStatus("ACTIVE");

        stockRoomLoc = LocationCode.create();
        stockRoomLoc.setId("sr1");
        stockRoomLoc.setCode("BG01-SR-R01-01-01");
        stockRoomLoc.setArea("STOCK_ROOM");
    }

    @Test
    void testCreateAssignmentSuccess() {
        when(productRepository.findById("p1")).thenReturn(Optional.of(prod1));
        when(locationCodeRepository.findById("loc1")).thenReturn(Optional.of(storeLoc1));
        when(planogramAssignmentRepository.findByLocationIdAndProductId("loc1", "p1"))
                .thenReturn(List.of());

        when(planogramAssignmentRepository.save(any(PlanogramAssignment.class))).thenAnswer(i -> {
            PlanogramAssignment p = i.getArgument(0);
            p.setId("pga-1");
            return p;
        });

        CreatePlanogramAssignmentRequest req = new CreatePlanogramAssignmentRequest();
        req.setProductId("p1");
        req.setLocationId("loc1");
        req.setFacings(2);
        req.setMinQty(5);
        req.setMaxQty(24);
        req.setIsPrimary(true);

        PlanogramAssignmentDto dto = planogramAssignmentService.createAssignment(req);

        assertNotNull(dto);
        assertEquals("p1", dto.getProductId());
        assertEquals("loc1", dto.getLocationId());
        assertEquals(2, dto.getFacings());
        assertEquals(5, dto.getMinQty());
        assertEquals(24, dto.getMaxQty());
    }

    @Test
    void testRejectOverlappingAssignment() {
        when(productRepository.findById("p1")).thenReturn(Optional.of(prod1));
        when(locationCodeRepository.findById("loc1")).thenReturn(Optional.of(storeLoc1));

        PlanogramAssignment existing = new PlanogramAssignment();
        existing.setId("pga-existing");
        when(planogramAssignmentRepository.findByLocationIdAndProductId("loc1", "p1"))
                .thenReturn(List.of(existing));

        CreatePlanogramAssignmentRequest req = new CreatePlanogramAssignmentRequest();
        req.setProductId("p1");
        req.setLocationId("loc1");
        req.setFacings(1);
        req.setMinQty(2);
        req.setMaxQty(10);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            planogramAssignmentService.createAssignment(req);
        });

        assertTrue(ex.getMessage().contains("Overlapping planogram assignment exists"));
    }

    @Test
    void testRejectNonStoreLocation() {
        when(productRepository.findById("p1")).thenReturn(Optional.of(prod1));
        when(locationCodeRepository.findById("sr1")).thenReturn(Optional.of(stockRoomLoc));

        CreatePlanogramAssignmentRequest req = new CreatePlanogramAssignmentRequest();
        req.setProductId("p1");
        req.setLocationId("sr1");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            planogramAssignmentService.createAssignment(req);
        });

        assertTrue(ex.getMessage().contains("Planogram assignment can only be made to STORE floor locations"));
    }

    @Test
    void testBayLevelGridAggregation() {
        when(locationCodeRepository.findAll()).thenReturn(List.of(storeLoc1, storeLoc2));

        PlanogramAssignment pa1 = new PlanogramAssignment("pga-1", storeLoc1, prod1, 2, 5, 20, true, LocalDateTime.now().minusDays(1), null);
        when(planogramAssignmentRepository.findActiveByLocation(eq("loc1"), any()))
                .thenReturn(List.of(pa1));
        when(planogramAssignmentRepository.findActiveByLocation(eq("loc2"), any()))
                .thenReturn(List.of());

        PlanogramGridDto grid = planogramAssignmentService.getGrid("BEV", "A01");

        assertNotNull(grid);
        assertTrue(grid.getBays().contains("B01"));
        assertTrue(grid.getLevels().contains("S01"));
        assertTrue(grid.getLevels().contains("S02"));
        assertTrue(grid.getSlots().containsKey("B01_S01"));
    }

    @Test
    void testReportsUnassignedAndEmpty() {
        when(planogramAssignmentRepository.findProductIdsWithoutStoreAssignment(any()))
                .thenReturn(List.of("p2"));
        when(productRepository.findAllById(List.of("p2"))).thenReturn(List.of(prod2));

        List<Product> unassigned = planogramAssignmentService.getUnassignedProducts();
        assertEquals(1, unassigned.size());
        assertEquals("p2", unassigned.get(0).getId());

        when(planogramAssignmentRepository.findStoreLocationIdsWithoutAssignment(any()))
                .thenReturn(List.of("loc2"));
        when(locationCodeRepository.findAllById(List.of("loc2"))).thenReturn(List.of(storeLoc2));

        List<LocationCode> emptyLocs = planogramAssignmentService.getEmptyLocations();
        assertEquals(1, emptyLocs.size());
        assertEquals("loc2", emptyLocs.get(0).getId());
    }
}
