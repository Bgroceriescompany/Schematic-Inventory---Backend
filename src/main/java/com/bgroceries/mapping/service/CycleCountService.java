package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CycleCountService {

    private final CountSessionRepository countSessionRepository;
    private final CountLineRepository countLineRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final StockOnHandRepository stockOnHandRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final PlanogramAssignmentRepository planogramAssignmentRepository;

    public CycleCountService(CountSessionRepository countSessionRepository,
                             CountLineRepository countLineRepository,
                             LocationCodeRepository locationCodeRepository,
                             StockOnHandRepository stockOnHandRepository,
                             StockMovementRepository stockMovementRepository,
                             ProductRepository productRepository,
                             PlanogramAssignmentRepository planogramAssignmentRepository) {
        this.countSessionRepository = countSessionRepository;
        this.countLineRepository = countLineRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.stockOnHandRepository = stockOnHandRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.planogramAssignmentRepository = planogramAssignmentRepository;
    }

    /**
     * Create a cycle count session (status DRAFT).
     * Uses batch queries to avoid N+1 query loop across locations.
     */
    @Transactional
    public CycleCountSessionDto createSession(CreateCycleCountRequest req) {
        String sessionNo = "CC-" + DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDate.now()) +
                "-" + String.format("%03d", (int)(Math.random() * 900 + 100));

        CountSession session = new CountSession();
        session.setId("cs-" + UUID.randomUUID().toString().substring(0, 8));
        session.setSessionNo(sessionNo);
        session.setZoneCode(req.getZoneCode());
        session.setCreatedBy(req.getCreatedBy() != null ? req.getCreatedBy() : "Store Staff");
        session.setNotes(req.getNotes());
        session.setStatus("DRAFT");
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());

        CountSession savedSession = countSessionRepository.save(session);

        // Find locations matching zone/area filters
        List<LocationCode> targetLocations;
        if (req.getZoneCode() != null && !req.getZoneCode().trim().isEmpty()) {
            targetLocations = locationCodeRepository.findByZoneOrderByCodeAsc(req.getZoneCode().trim());
        } else if ("STOCK_ROOM".equalsIgnoreCase(req.getArea())) {
            targetLocations = locationCodeRepository.findStockRoomLocations();
        } else {
            targetLocations = locationCodeRepository.findMainStoreLocations();
        }

        List<String> targetLocationIds = targetLocations.stream().map(LocationCode::getId).collect(Collectors.toList());

        // BATCH QUERY: fetch stocks for all locations in 1 query (no N+1!)
        List<StockOnHand> allStocks = stockOnHandRepository.findByLocationIds(targetLocationIds);
        Map<String, List<StockOnHand>> stocksByLocId = allStocks.stream()
                .collect(Collectors.groupingBy(s -> s.getLocation().getId()));

        // BATCH QUERY: fetch planogram assignments for all locations in 1 query (no N+1!)
        List<PlanogramAssignment> allAssignments = planogramAssignmentRepository.findActiveByLocationIdsWithProduct(
                targetLocationIds, LocalDateTime.now());
        Map<String, List<PlanogramAssignment>> assignmentsByLocId = allAssignments.stream()
                .collect(Collectors.groupingBy(pa -> pa.getLocation().getId()));

        List<CountLine> lines = new ArrayList<>();

        for (LocationCode loc : targetLocations) {
            List<StockOnHand> stocks = stocksByLocId.getOrDefault(loc.getId(), Collections.emptyList());
            List<PlanogramAssignment> assignments = assignmentsByLocId.getOrDefault(loc.getId(), Collections.emptyList());

            Set<String> processedProductIds = new HashSet<>();
            for (StockOnHand s : stocks) {
                if (s.getProduct() == null) continue;
                CountLine line = new CountLine();
                line.setId("cl-" + UUID.randomUUID().toString().substring(0, 8));
                line.setSessionId(savedSession.getId());
                line.setLocation(loc);
                line.setProduct(s.getProduct());
                line.setBatchNo(s.getBatchNo());
                line.setSystemQty(s.getQty() != null ? s.getQty() : 0);
                line.setCountedQty(null);
                line.setVarianceQty(0);
                line.setStatus("PENDING");
                line.setCreatedAt(LocalDateTime.now());
                line.setUpdatedAt(LocalDateTime.now());
                lines.add(line);
                processedProductIds.add(s.getProduct().getId());
            }

            for (PlanogramAssignment pa : assignments) {
                if (pa.getProduct() != null && !processedProductIds.contains(pa.getProduct().getId())) {
                    CountLine line = new CountLine();
                    line.setId("cl-" + UUID.randomUUID().toString().substring(0, 8));
                    line.setSessionId(savedSession.getId());
                    line.setLocation(loc);
                    line.setProduct(pa.getProduct());
                    line.setBatchNo(null);
                    line.setSystemQty(0);
                    line.setCountedQty(null);
                    line.setVarianceQty(0);
                    line.setStatus("PENDING");
                    line.setCreatedAt(LocalDateTime.now());
                    line.setUpdatedAt(LocalDateTime.now());
                    lines.add(line);
                    processedProductIds.add(pa.getProduct().getId());
                }
            }
        }

        countLineRepository.saveAll(lines);
        savedSession.setTotalLines(lines.size());
        countSessionRepository.save(savedSession);

        CycleCountSessionDto dto = CycleCountSessionDto.fromEntity(savedSession);
        dto.setLines(lines.stream().map(CycleCountLineDto::fromEntity).collect(Collectors.toList()));
        return dto;
    }

    @Transactional
    public CycleCountSessionDto startCounting(String sessionId) {
        CountSession session = getSessionOrThrow(sessionId);
        if ("APPROVED".equalsIgnoreCase(session.getStatus())) {
            throw new IllegalStateException("Cannot start counting on an approved session");
        }
        session.setStatus("COUNTING");
        session.setUpdatedAt(LocalDateTime.now());
        countSessionRepository.save(session);
        return getSessionWithLines(sessionId);
    }

    @Transactional
    public CycleCountSessionDto recordCounts(String sessionId, RecordCountRequest req) {
        CountSession session = getSessionOrThrow(sessionId);
        if ("APPROVED".equalsIgnoreCase(session.getStatus())) {
            throw new IllegalStateException("Cannot record counts on an approved session");
        }

        if (req.getCounts() != null && !req.getCounts().isEmpty()) {
            List<CountLine> lines = countLineRepository.findBySessionId(sessionId);
            Map<String, CountLine> lineMap = lines.stream().collect(Collectors.toMap(CountLine::getId, l -> l));

            int countedCount = 0;
            int discrepancyCount = 0;

            for (Map.Entry<String, Integer> entry : req.getCounts().entrySet()) {
                CountLine line = lineMap.get(entry.getKey());
                if (line != null && entry.getValue() != null) {
                    int counted = entry.getValue();
                    // STRICT GUARD: Reject negative counts
                    if (counted < 0) {
                        throw new IllegalArgumentException("Counted quantity cannot be negative for product: " + 
                                (line.getProduct() != null ? line.getProduct().getNameEn() : line.getId()));
                    }

                    line.setCountedQty(counted);
                    int variance = counted - line.getSystemQty();
                    line.setVarianceQty(variance);
                    line.setStatus(variance == 0 ? "MATCHED" : "DISCREPANCY");
                    line.setUpdatedAt(LocalDateTime.now());
                    countLineRepository.save(line);
                }
            }

            for (CountLine l : lines) {
                if (l.getCountedQty() != null) {
                    countedCount++;
                    if (l.getVarianceQty() != 0) discrepancyCount++;
                }
            }

            session.setCountedLines(countedCount);
            session.setDiscrepancyLines(discrepancyCount);
            session.setUpdatedAt(LocalDateTime.now());
            countSessionRepository.save(session);
        }

        return getSessionWithLines(sessionId);
    }

    @Transactional
    public CycleCountSessionDto submitForReview(String sessionId) {
        CountSession session = getSessionOrThrow(sessionId);
        if ("APPROVED".equalsIgnoreCase(session.getStatus())) {
            throw new IllegalStateException("Cannot submit review on an approved session");
        }
        session.setStatus("REVIEW");
        session.setUpdatedAt(LocalDateTime.now());
        countSessionRepository.save(session);
        return getSessionWithLines(sessionId);
    }

    /**
     * Manager approval: creates ADJUST movements with reason and updates stock ledger.
     */
    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@stockDocumentAccess.canApproveCount(#p0)")
    public CycleCountSessionDto approveSession(String sessionId, String approvedBy, String notes) {
        CountSession session = getSessionOrThrow(sessionId);
        if ("APPROVED".equalsIgnoreCase(session.getStatus())) {
            throw new IllegalStateException("Session is already approved");
        }

        List<CountLine> lines = countLineRepository.findBySessionId(sessionId);

        for (CountLine line : lines) {
            if (line.getCountedQty() == null) continue;
            int countedQty = line.getCountedQty();
            if (countedQty < 0) {
                throw new IllegalStateException("Invalid negative counted quantity found in line: " + line.getId());
            }

            int variance = line.getVarianceQty();
            if (variance == 0) continue;

            Product product = line.getProduct();
            LocationCode location = line.getLocation();

            // Create ADJUST movement
            StockMovement movement = new StockMovement();
            movement.setId("mv-adj-" + UUID.randomUUID().toString().substring(0, 8));
            movement.setProduct(product);
            movement.setQty(Math.abs(variance));
            movement.setType("ADJUST");
            movement.setBatchNo(line.getBatchNo());
            movement.setRefDoc(session.getSessionNo());
            movement.setReason("Cycle Count Session #" + session.getSessionNo() + " variance (" +
                    (variance > 0 ? "+" : "") + variance + "): " + (notes != null ? notes : "Approved count"));
            movement.setUserId(approvedBy != null ? approvedBy : "Manager");
            movement.setCreatedAt(LocalDateTime.now());

            if (variance > 0) {
                movement.setFromLocation(null);
                movement.setToLocation(location);
            } else {
                movement.setFromLocation(location);
                movement.setToLocation(null);
            }
            stockMovementRepository.save(movement);

            // Update StockOnHand with pessimistic update
            Optional<StockOnHand> sohOpt = stockOnHandRepository.findForUpdateByProductAndLocationAndBatch(
                    product.getId(), location.getId(), line.getBatchNo());
            if (sohOpt.isPresent()) {
                StockOnHand soh = sohOpt.get();
                soh.setQty(countedQty);
                soh.setUpdatedAt(LocalDateTime.now());
                stockOnHandRepository.save(soh);
            } else if (variance > 0) {
                StockOnHand soh = new StockOnHand();
                soh.setId("soh-" + UUID.randomUUID().toString().substring(0, 8));
                soh.setProduct(product);
                soh.setLocation(location);
                soh.setBatchNo(line.getBatchNo());
                soh.setQty(countedQty);
                soh.setUpdatedAt(LocalDateTime.now());
                stockOnHandRepository.save(soh);
            }
        }

        session.setStatus("APPROVED");
        session.setApprovedBy(approvedBy != null ? approvedBy : "Manager");
        session.setApprovedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        if (notes != null) session.setNotes(notes);
        countSessionRepository.save(session);

        return getSessionWithLines(sessionId);
    }

    @Transactional(readOnly = true)
    public List<CycleCountSessionDto> listSessions() {
        return countSessionRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(CycleCountSessionDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CycleCountSessionDto getSessionWithLines(String sessionId) {
        CountSession session = getSessionOrThrow(sessionId);
        CycleCountSessionDto dto = CycleCountSessionDto.fromEntity(session);
        // Uses JOIN FETCH query to eliminate N+1 queries when mapping lines
        List<CountLine> lines = countLineRepository.findBySessionIdWithLocationAndProduct(sessionId);
        dto.setLines(lines.stream().map(CycleCountLineDto::fromEntity).collect(Collectors.toList()));
        return dto;
    }

    @Transactional
    public void deleteSession(String sessionId) {
        CountSession session = getSessionOrThrow(sessionId);
        if ("APPROVED".equalsIgnoreCase(session.getStatus())) {
            throw new IllegalStateException("Cannot delete an approved cycle count session");
        }
        countLineRepository.deleteBySessionId(sessionId);
        countSessionRepository.delete(session);
    }

    private CountSession getSessionOrThrow(String sessionId) {
        return countSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Cycle count session not found: " + sessionId));
    }
}
