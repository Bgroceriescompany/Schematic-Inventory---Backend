package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.DashboardMetricsDto;
import com.bgroceries.mapping.dto.ExpiryReportItemDto;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DashboardMetricsServiceTest {

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PlanogramAssignmentRepository planogramAssignmentRepository;

    @Mock
    private ReplenishmentTaskRepository replenishmentTaskRepository;

    @Mock
    private CountSessionRepository countSessionRepository;

    @Mock
    private ExpiryReportService expiryReportService;

    @InjectMocks
    private DashboardMetricsService dashboardMetricsService;

    @Test
    void testMetricsCalculation() {
        when(locationCodeRepository.count()).thenReturn(100L);

        LocationCode loc1 = LocationCode.create();
        loc1.setId("loc-1");
        StockOnHand s1 = new StockOnHand();
        s1.setLocation(loc1);
        s1.setQty(10);

        when(stockOnHandRepository.findAll()).thenReturn(Collections.singletonList(s1));
        when(planogramAssignmentRepository.findProductIdsWithoutStoreAssignment(any()))
                .thenReturn(Arrays.asList("p-unmapped-1", "p-unmapped-2"));

        // Store stock sums mock
        List<Object[]> sumList = new ArrayList<>();
        sumList.add(new Object[]{"prod-1", "loc-1", 3L}); // current qty is 3
        when(stockOnHandRepository.sumStoreQtyGroupedByProductAndLocation()).thenReturn(sumList);

        // Planogram assignment mock: min_qty = 5, current = 3 -> below min!
        Product prod1 = new Product();
        prod1.setId("prod-1");
        PlanogramAssignment pa1 = new PlanogramAssignment();
        pa1.setProduct(prod1);
        pa1.setLocation(loc1);
        pa1.setMinQty(5);
        when(planogramAssignmentRepository.findAllActiveStoreAssignments(any()))
                .thenReturn(Collections.singletonList(pa1));

        // Expiry report mock
        ExpiryReportItemDto expItem = new ExpiryReportItemDto();
        expItem.setDaysRemaining(5); // <= 7d
        when(expiryReportService.getExpiryReport(30)).thenReturn(Collections.singletonList(expItem));

        when(replenishmentTaskRepository.findByStatusOrderByCreatedAtDesc(ReplenishmentStatus.OPEN))
                .thenReturn(Collections.emptyList());
        when(replenishmentTaskRepository.findByStatusOrderByCreatedAtDesc(ReplenishmentStatus.IN_PROGRESS))
                .thenReturn(Collections.emptyList());

        when(countSessionRepository.findByStatus("DRAFT")).thenReturn(Collections.emptyList());
        when(countSessionRepository.findByStatus("COUNTING")).thenReturn(Collections.emptyList());
        when(countSessionRepository.findByStatus("REVIEW")).thenReturn(Collections.emptyList());

        DashboardMetricsDto dto = dashboardMetricsService.getMetrics();

        assertNotNull(dto);
        assertEquals(100, dto.getTotalLocations());
        assertEquals(1, dto.getOccupiedLocations());
        assertEquals(1.0, dto.getLocationsOccupiedPct());
        assertEquals(99, dto.getEmptySlotsCount());
        assertEquals(2, dto.getProductsWithoutLocationCount());
        assertEquals(1, dto.getBelowMinSlotsCount());
        assertEquals(1, dto.getExpiring7Days());
    }
}
