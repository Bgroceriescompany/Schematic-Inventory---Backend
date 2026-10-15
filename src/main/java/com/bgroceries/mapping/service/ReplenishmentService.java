package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReplenishmentService {

    private final ReplenishmentTaskRepository replenishmentTaskRepository;
    private final PlanogramAssignmentRepository planogramAssignmentRepository;
    private final ProductRepository productRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final StockOnHandRepository stockOnHandRepository;
    private final StockMovementService stockMovementService;
    private final RefillLogRepository refillLogRepository;

    public ReplenishmentService(
            ReplenishmentTaskRepository replenishmentTaskRepository,
            PlanogramAssignmentRepository planogramAssignmentRepository,
            ProductRepository productRepository,
            LocationCodeRepository locationCodeRepository,
            StockOnHandRepository stockOnHandRepository,
            StockMovementService stockMovementService,
            RefillLogRepository refillLogRepository) {
        this.replenishmentTaskRepository = replenishmentTaskRepository;
        this.planogramAssignmentRepository = planogramAssignmentRepository;
        this.productRepository = productRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.stockOnHandRepository = stockOnHandRepository;
        this.stockMovementService = stockMovementService;
        this.refillLogRepository = refillLogRepository;
    }

    /**
     * GET /api/replenish/suggestions
     * Slots where shelf qty < min_qty and stock room has stock,
     * with suggested quantity (up to max_qty) and source rack ordered by oldest expiry first.
     */
    @Transactional(readOnly = true)
    public List<ReplenishSuggestionDto> getSuggestions() {
        LocalDateTime now = LocalDateTime.now();
        List<PlanogramAssignment> assignments = planogramAssignmentRepository.findAllActiveStoreAssignments(now);
        List<ReplenishSuggestionDto> suggestions = new ArrayList<>();

        for (PlanogramAssignment pa : assignments) {
            Product product = pa.getProduct();
            LocationCode shelfLoc = pa.getLocation();

            if (product == null || shelfLoc == null || "INACTIVE".equalsIgnoreCase(shelfLoc.getStatus())) {
                continue;
            }

            // 1. Current shelf stock
            List<StockOnHand> shelfStocks = stockOnHandRepository.findByProductAndLocation(product.getId(), shelfLoc.getId());
            int currentShelfQty = shelfStocks.stream().mapToInt(StockOnHand::getQty).sum();

            // Check if shelf qty < min_qty
            int minQty = pa.getMinQty();
            int maxQty = pa.getMaxQty();

            if (currentShelfQty < minQty) {
                // 2. Check stock room reserve
                List<StockOnHand> stockRoomStocks = stockOnHandRepository.findByProductId(product.getId()).stream()
                        .filter(s -> s.getLocation() != null && "STOCK_ROOM".equalsIgnoreCase(s.getLocation().getArea()))
                        .filter(s -> !"INACTIVE".equalsIgnoreCase(s.getLocation().getStatus()))
                        .filter(s -> s.getQty() != null && s.getQty() > 0)
                        .sorted((a, b) -> {
                            // Sort by oldest expiry date first (FEFO)
                            String expA = a.getExpiryDate() != null ? a.getExpiryDate().trim() : "";
                            String expB = b.getExpiryDate() != null ? b.getExpiryDate().trim() : "";
                            if (!expA.isEmpty() && !expB.isEmpty()) {
                                int c = expA.compareTo(expB);
                                if (c != 0) return c;
                            } else if (!expA.isEmpty()) {
                                return -1;
                            } else if (!expB.isEmpty()) {
                                return 1;
                            }
                            // Fallback FIFO by createdAt
                            LocalDateTime ca = a.getCreatedAt() != null ? a.getCreatedAt() : LocalDateTime.MIN;
                            LocalDateTime cb = b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.MIN;
                            return ca.compareTo(cb);
                        })
                        .collect(Collectors.toList());

                if (!stockRoomStocks.isEmpty()) {
                    int totalStockRoomQty = stockRoomStocks.stream().mapToInt(StockOnHand::getQty).sum();
                    int maxNeeded = Math.max(0, maxQty - currentShelfQty);
                    int suggestedQty = Math.min(maxNeeded, totalStockRoomQty);

                    if (suggestedQty > 0) {
                        StockOnHand primarySource = stockRoomStocks.get(0);

                        ReplenishSuggestionDto dto = new ReplenishSuggestionDto();
                        dto.setProductId(product.getId());
                        dto.setProductSku(product.getSku());
                        dto.setProductNameEn(product.getNameEn());
                        dto.setProductNameKm(product.getNameKm());
                        dto.setProductBarcode(product.getBarcode());
                        dto.setProductUnit(product.getUnit());
                        dto.setTemperatureClass(product.getTemperatureClass());

                        dto.setShelfLocationId(shelfLoc.getId());
                        dto.setShelfLocationCode(shelfLoc.getCode());
                        dto.setShelfLocationFullCode(shelfLoc.getFullCode());
                        dto.setShelfAisle(shelfLoc.getAisle());
                        dto.setShelfBay(shelfLoc.getBay());
                        dto.setShelfLevel(shelfLoc.getShelf());

                        dto.setCurrentShelfQty(currentShelfQty);
                        dto.setMinQty(minQty);
                        dto.setMaxQty(maxQty);
                        dto.setSuggestedQty(suggestedQty);

                        dto.setSourceLocationId(primarySource.getLocation().getId());
                        dto.setSourceLocationCode(primarySource.getLocation().getCode());
                        dto.setSourceLocationFullCode(primarySource.getLocation().getFullCode());
                        dto.setBatchNo(primarySource.getBatchNo());
                        dto.setExpiryDate(primarySource.getExpiryDate());
                        dto.setStockRoomAvailableQty(primarySource.getQty());

                        suggestions.add(dto);
                    }
                }
            }
        }

        // Sort by deficit priority (highest deficit first)
        suggestions.sort((a, b) -> {
            int defA = a.getMinQty() - a.getCurrentShelfQty();
            int defB = b.getMinQty() - b.getCurrentShelfQty();
            return Integer.compare(defB, defA);
        });

        return suggestions;
    }

    @Transactional(readOnly = true)
    public List<ReplenishmentTaskDto> getTasks(ReplenishmentStatus status, String assignedTo, String productId, String shelfLocId) {
        return replenishmentTaskRepository.findTasks(status, assignedTo, productId, shelfLocId)
                .stream().map(ReplenishmentTaskDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public ReplenishmentTaskDto createTask(CreateReplenishTaskRequest req) {
        Product product = productRepository.findById(req.getProductId().trim())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + req.getProductId()));

        LocationCode shelfLoc = locationCodeRepository.findById(req.getShelfLocationId().trim())
                .or(() -> locationCodeRepository.findByCode(req.getShelfLocationId().trim()))
                .or(() -> locationCodeRepository.findByFullCode(req.getShelfLocationId().trim()))
                .orElseThrow(() -> new IllegalArgumentException("Shelf location not found: " + req.getShelfLocationId()));

        LocationCode sourceLoc = null;
        if (req.getSourceLocationId() != null && !req.getSourceLocationId().trim().isEmpty()) {
            sourceLoc = locationCodeRepository.findById(req.getSourceLocationId().trim())
                    .or(() -> locationCodeRepository.findByCode(req.getSourceLocationId().trim()))
                    .or(() -> locationCodeRepository.findByFullCode(req.getSourceLocationId().trim()))
                    .orElse(null);
        }

        // If source location not provided, find best stock room rack with stock
        if (sourceLoc == null) {
            List<StockOnHand> stocks = stockOnHandRepository.findByProductId(product.getId()).stream()
                    .filter(s -> s.getLocation() != null && "STOCK_ROOM".equalsIgnoreCase(s.getLocation().getArea()) && s.getQty() > 0)
                    .collect(Collectors.toList());
            if (!stocks.isEmpty()) {
                sourceLoc = stocks.get(0).getLocation();
                if (req.getBatchNo() == null) req.setBatchNo(stocks.get(0).getBatchNo());
                if (req.getExpiryDate() == null) req.setExpiryDate(stocks.get(0).getExpiryDate());
            }
        }

        ReplenishmentTask task = new ReplenishmentTask();
        task.setId("TSK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
        task.setProduct(product);
        task.setShelfLocation(shelfLoc);
        task.setSourceLocation(sourceLoc);
        task.setSuggestedQty(req.getSuggestedQty() != null ? req.getSuggestedQty() : req.getRequestedQty());
        task.setRequestedQty(req.getRequestedQty());
        task.setBatchNo(req.getBatchNo());
        task.setExpiryDate(req.getExpiryDate());

        if (req.getAssignedTo() != null && !req.getAssignedTo().trim().isEmpty()) {
            task.setAssignedTo(req.getAssignedTo().trim());
            task.setStatus(ReplenishmentStatus.IN_PROGRESS);
        } else {
            task.setStatus(ReplenishmentStatus.OPEN);
        }

        ReplenishmentTask saved = replenishmentTaskRepository.save(task);
        return ReplenishmentTaskDto.fromEntity(saved);
    }

    @Transactional
    public ReplenishmentTaskDto assignTask(String taskId, String assignedTo) {
        ReplenishmentTask task = findTask(taskId);
        task.setAssignedTo(assignedTo);
        task.setStatus(ReplenishmentStatus.IN_PROGRESS);
        return ReplenishmentTaskDto.fromEntity(replenishmentTaskRepository.save(task));
    }

    @Transactional
    public ReplenishmentTaskDto startTask(String taskId, String operator) {
        ReplenishmentTask task = findTask(taskId);
        if (task.getStatus() == ReplenishmentStatus.DONE || task.getStatus() == ReplenishmentStatus.CANCELLED) {
            throw new IllegalStateException("Task is already " + task.getStatus());
        }
        if (task.getAssignedTo() == null || task.getAssignedTo().trim().isEmpty()) {
            task.setAssignedTo(operator);
        }
        task.setStatus(ReplenishmentStatus.IN_PROGRESS);
        return ReplenishmentTaskDto.fromEntity(replenishmentTaskRepository.save(task));
    }

    @Transactional
    public ReplenishmentTaskDto scanSourceRack(String taskId, String scannedCode) {
        ReplenishmentTask task = findTask(taskId);
        if (task.getStatus() == ReplenishmentStatus.DONE || task.getStatus() == ReplenishmentStatus.CANCELLED) {
            throw new IllegalStateException("Task is already " + task.getStatus());
        }

        LocationCode source = task.getSourceLocation();
        if (source == null) {
            throw new IllegalStateException("Task has no source stock-room rack assigned");
        }

        String clean = scannedCode != null ? scannedCode.trim() : "";
        boolean match = clean.equalsIgnoreCase(source.getCode()) ||
                        clean.equalsIgnoreCase(source.getFullCode()) ||
                        clean.equalsIgnoreCase(source.getBarcode()) ||
                        clean.equalsIgnoreCase(source.getId());

        if (!match) {
            throw new IllegalArgumentException("Invalid Rack Scan: Scanned [" + clean +
                    "] does not match expected stock-room rack [" + source.getCode() + "].");
        }

        task.setSourceRackScanned(true);
        task.setScannedSourceCode(clean);
        return ReplenishmentTaskDto.fromEntity(replenishmentTaskRepository.save(task));
    }

    @Transactional
    public ReplenishmentTaskDto scanShelfLabel(String taskId, String scannedCode) {
        ReplenishmentTask task = findTask(taskId);
        if (task.getStatus() == ReplenishmentStatus.DONE || task.getStatus() == ReplenishmentStatus.CANCELLED) {
            throw new IllegalStateException("Task is already " + task.getStatus());
        }

        LocationCode shelf = task.getShelfLocation();
        String clean = scannedCode != null ? scannedCode.trim() : "";
        boolean match = clean.equalsIgnoreCase(shelf.getCode()) ||
                        clean.equalsIgnoreCase(shelf.getFullCode()) ||
                        clean.equalsIgnoreCase(shelf.getBarcode()) ||
                        clean.equalsIgnoreCase(shelf.getId());

        if (!match) {
            throw new IllegalArgumentException("Invalid Shelf Scan: Scanned [" + clean +
                    "] does not match target shelf [" + shelf.getCode() + "].");
        }

        task.setShelfLabelScanned(true);
        task.setScannedShelfCode(clean);
        return ReplenishmentTaskDto.fromEntity(replenishmentTaskRepository.save(task));
    }

    /**
     * Completes a replenishment task.
     * Enforces scan confirmation of BOTH the stock-room rack AND shelf label before DONE.
     * Executes REPLENISH ledger movement and links movement_id and refill_log_id.
     */
    @Transactional
    public ReplenishmentTaskDto completeTask(String taskId, CompleteReplenishTaskRequest req) {
        ReplenishmentTask task = findTask(taskId);

        if (task.getStatus() == ReplenishmentStatus.DONE) {
            return ReplenishmentTaskDto.fromEntity(task);
        }
        if (task.getStatus() == ReplenishmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot complete cancelled task");
        }

        // REQUIREMENT: Scan confirmation of the stock-room rack AND the shelf label before DONE
        if (!Boolean.TRUE.equals(task.getSourceRackScanned())) {
            throw new IllegalStateException("Verification required: Stock-room rack has NOT been scanned and confirmed.");
        }
        if (!Boolean.TRUE.equals(task.getShelfLabelScanned())) {
            throw new IllegalStateException("Verification required: Shelf label has NOT been scanned and confirmed.");
        }

        int confirmedQty = (req != null && req.getConfirmedQty() != null && req.getConfirmedQty() > 0)
                ? req.getConfirmedQty()
                : task.getRequestedQty();
        task.setConfirmedQty(confirmedQty);

        String operator = (req != null && req.getOperator() != null && !req.getOperator().trim().isEmpty())
                ? req.getOperator().trim()
                : (task.getAssignedTo() != null ? task.getAssignedTo() : "Stock Staff");

        // Execute REPLENISH Stock Movement
        TransferStockRequest transferReq = new TransferStockRequest();
        transferReq.setProductId(task.getProduct().getId());
        transferReq.setFromLocationId(task.getSourceLocation().getId());
        transferReq.setToLocationId(task.getShelfLocation().getId());
        transferReq.setQty(confirmedQty);
        transferReq.setBatchNo(task.getBatchNo());
        transferReq.setType("REPLENISH");
        transferReq.setRefDoc(task.getId());
        transferReq.setReason("Task completed: " + task.getId());
        transferReq.setUserId(operator);

        StockMovement movement = stockMovementService.transfer(transferReq);
        task.setMovementId(movement.getId());

        // Create legacy RefillLog for historical dashboard parity
        RefillLog log = new RefillLog();
        log.setId("REF-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4));
        log.setProductId(task.getProduct().getId());
        log.setProductSku(task.getProduct().getSku());
        log.setProductName(task.getProduct().getNameEn());
        log.setLocationCode(task.getShelfLocation().getCode());
        log.setMainStoreLocationCode(task.getShelfLocation().getCode());
        log.setStockRoomLocationCode(task.getSourceLocation().getCode());
        log.setQuantity(confirmedQty);
        log.setBatchLot(task.getBatchNo());
        log.setExpiryDate(task.getExpiryDate());
        log.setMovementId(movement.getId());
        log.setOperator(operator);
        log.setArea("STORE");
        log.setVerificationStatus("VERIFIED");
        log.setNotes("Completed via replenishment task " + task.getId() + " (Dual physical scan confirmed)");
        RefillLog savedLog = refillLogRepository.save(log);
        task.setRefillLogId(savedLog.getId());

        task.setStatus(ReplenishmentStatus.DONE);
        task.setCompletedAt(LocalDateTime.now());

        ReplenishmentTask saved = replenishmentTaskRepository.save(task);
        return ReplenishmentTaskDto.fromEntity(saved);
    }

    @Transactional
    public ReplenishmentTaskDto cancelTask(String taskId, String reason) {
        ReplenishmentTask task = findTask(taskId);
        if (task.getStatus() == ReplenishmentStatus.DONE) {
            throw new IllegalStateException("Cannot cancel an already completed replenishment task");
        }
        task.setStatus(ReplenishmentStatus.CANCELLED);
        return ReplenishmentTaskDto.fromEntity(replenishmentTaskRepository.save(task));
    }

    private ReplenishmentTask findTask(String taskId) {
        return replenishmentTaskRepository.findById(taskId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Replenishment task not found: " + taskId));
    }
}
