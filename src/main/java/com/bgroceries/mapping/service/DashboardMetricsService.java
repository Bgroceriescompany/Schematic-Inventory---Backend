package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.DashboardMetricsDto;
import com.bgroceries.mapping.dto.ExpiryReportItemDto;
import com.bgroceries.mapping.entity.PlanogramAssignment;
import com.bgroceries.mapping.entity.ReplenishmentStatus;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class DashboardMetricsService {

    private final LocationCodeRepository locationCodeRepository;
    private final StockOnHandRepository stockOnHandRepository;
    private final ProductRepository productRepository;
    private final PlanogramAssignmentRepository planogramAssignmentRepository;
    private final ReplenishmentTaskRepository replenishmentTaskRepository;
    private final CountSessionRepository countSessionRepository;
    private final ExpiryReportService expiryReportService;

    public DashboardMetricsService(LocationCodeRepository locationCodeRepository,
                                  StockOnHandRepository stockOnHandRepository,
                                  ProductRepository productRepository,
                                  PlanogramAssignmentRepository planogramAssignmentRepository,
                                  ReplenishmentTaskRepository replenishmentTaskRepository,
                                  CountSessionRepository countSessionRepository,
                                  ExpiryReportService expiryReportService) {
        this.locationCodeRepository = locationCodeRepository;
        this.stockOnHandRepository = stockOnHandRepository;
        this.productRepository = productRepository;
        this.planogramAssignmentRepository = planogramAssignmentRepository;
        this.replenishmentTaskRepository = replenishmentTaskRepository;
        this.countSessionRepository = countSessionRepository;
        this.expiryReportService = expiryReportService;
    }

    @Transactional(readOnly = true)
    public DashboardMetricsDto getMetrics() {
        DashboardMetricsDto dto = new DashboardMetricsDto();

        int totalLocations = (int) locationCodeRepository.count();
        dto.setTotalLocations(totalLocations);

        List<StockOnHand> allStocks = stockOnHandRepository.findAll();
        Set<String> occupiedLocationIds = new HashSet<>();
        for (StockOnHand s : allStocks) {
            if (s.getQty() != null && s.getQty() > 0 && s.getLocation() != null) {
                occupiedLocationIds.add(s.getLocation().getId());
            }
        }
        int occupiedLocations = occupiedLocationIds.size();
        dto.setOccupiedLocations(occupiedLocations);

        double pct = totalLocations > 0 ? (occupiedLocations * 100.0) / totalLocations : 0.0;
        dto.setLocationsOccupiedPct(Math.round(pct * 10.0) / 10.0);
        dto.setEmptySlotsCount(Math.max(0, totalLocations - occupiedLocations));

        // Products without location
        List<String> unmappedProductIds = planogramAssignmentRepository.findProductIdsWithoutStoreAssignment(LocalDateTime.now());
        dto.setProductsWithoutLocationCount(unmappedProductIds.size());

        // BATCH QUERY: Grouped sum query completely replaces the N+1 loop over planogram assignments
        List<Object[]> storeStockSums = stockOnHandRepository.sumStoreQtyGroupedByProductAndLocation();
        Map<String, Integer> stockMap = new HashMap<>(storeStockSums.size());
        for (Object[] row : storeStockSums) {
            String prodId = (String) row[0];
            String locId = (String) row[1];
            Long total = (Long) row[2];
            stockMap.put(prodId + "_" + locId, total != null ? total.intValue() : 0);
        }

        // Below min slots: evaluate in-memory using the pre-aggregated stockMap (0 extra queries!)
        List<PlanogramAssignment> activeStoreAssignments = planogramAssignmentRepository.findAllActiveStoreAssignments(LocalDateTime.now());
        int belowMin = 0;
        for (PlanogramAssignment pa : activeStoreAssignments) {
            int min = pa.getMinQty() != null ? pa.getMinQty() : 0;
            if (min <= 0) continue;
            int currentQty = stockMap.getOrDefault(pa.getProduct().getId() + "_" + pa.getLocation().getId(), 0);
            if (currentQty < min) {
                belowMin++;
            }
        }
        dto.setBelowMinSlotsCount(belowMin);

        // Expiry metrics
        List<ExpiryReportItemDto> expiryList = expiryReportService.getExpiryReport(30);
        int exp7 = 0;
        int exp14 = 0;
        int exp30 = 0;
        for (ExpiryReportItemDto item : expiryList) {
            if (item.getDaysRemaining() <= 7) exp7++;
            if (item.getDaysRemaining() <= 14) exp14++;
            if (item.getDaysRemaining() <= 30) exp30++;
        }
        dto.setExpiring7Days(exp7);
        dto.setExpiring14Days(exp14);
        dto.setExpiring30Days(exp30);
        dto.setExpiringSoonCount(exp30);

        // Open tasks
        int openReplenish = replenishmentTaskRepository.findByStatusOrderByCreatedAtDesc(ReplenishmentStatus.OPEN).size() +
                replenishmentTaskRepository.findByStatusOrderByCreatedAtDesc(ReplenishmentStatus.IN_PROGRESS).size();
        dto.setOpenReplenishTasksCount(openReplenish);

        int openCycleCounts = countSessionRepository.findByStatus("DRAFT").size() +
                countSessionRepository.findByStatus("COUNTING").size() +
                countSessionRepository.findByStatus("REVIEW").size();
        dto.setOpenCycleCountSessionsCount(openCycleCounts);

        return dto;
    }
}
