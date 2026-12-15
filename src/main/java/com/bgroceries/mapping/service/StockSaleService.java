package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class StockSaleService {

    private final StockMovementRepository stockMovementRepository;
    private final StockOnHandRepository stockOnHandRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final ProductRepository productRepository;
    private final SaleIdempotencyLockRepository saleIdempotencyLockRepository;

    // In-memory striped locks for fine-grained refDoc synchronization across threads
    private final ConcurrentHashMap<String, Object> refDocLocks = new ConcurrentHashMap<>();

    public StockSaleService(StockMovementRepository stockMovementRepository,
                            StockOnHandRepository stockOnHandRepository,
                            LocationCodeRepository locationCodeRepository,
                            ProductRepository productRepository,
                            SaleIdempotencyLockRepository saleIdempotencyLockRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.stockOnHandRepository = stockOnHandRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.productRepository = productRepository;
        this.saleIdempotencyLockRepository = saleIdempotencyLockRepository;
    }

    /**
     * POST /api/stock/sale
     * Idempotent by ref_doc.
     * Prevents race conditions via DB-backed idempotency table + striped thread lock.
     * Deducts stock from shelf locations using oldest-expiry-first (FEFO).
     * Enforces non-negative stock guards.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    @org.springframework.security.access.prepost.PreAuthorize("@stockLocationAccess.canManageArea('STORE')")
    public SaleOrderResponse processSale(SaleStockRequest req) {
        if (req.getRefDoc() == null || req.getRefDoc().trim().isEmpty()) {
            req.setRefDoc("SALE-" + System.currentTimeMillis());
        }
        String refDoc = req.getRefDoc().trim();

        // Synchronize on refDoc to prevent in-JVM parallel race conditions
        Object syncLock = refDocLocks.computeIfAbsent(refDoc, k -> new Object());
        synchronized (syncLock) {
            try {
                // 1. Check if order was already completed
                List<StockMovement> existingMovements = stockMovementRepository.findByRefDocAndType(refDoc, "SALE");
                if (!existingMovements.isEmpty()) {
                    return buildReplayResponse(refDoc, existingMovements);
                }

                // 2. Claim DB idempotency lock (enforces atomicity across distributed instances)
                try {
                    saleIdempotencyLockRepository.saveAndFlush(new SaleIdempotencyLock(refDoc, "PROCESSING"));
                } catch (DataIntegrityViolationException dive) {
                    // Another concurrent transaction just claimed this refDoc
                    List<StockMovement> recheck = stockMovementRepository.findByRefDocAndType(refDoc, "SALE");
                    if (!recheck.isEmpty()) {
                        return buildReplayResponse(refDoc, recheck);
                    }
                    throw new IllegalStateException("Sale order " + refDoc + " is currently being processed by another transaction.");
                }

                if (req.getItems() == null || req.getItems().isEmpty()) {
                    throw new IllegalArgumentException("Sale request must contain at least one item");
                }

                List<StockMovement> createdMovements = new ArrayList<>();
                List<PickListItemDto> pickList = new ArrayList<>();
                int totalQty = 0;

                for (SaleOrderItemDto item : req.getItems()) {
                    if (item.getQty() == null || item.getQty() <= 0) {
                        continue;
                    }

                    Product product = findProduct(item);
                    int neededQty = item.getQty();
                    totalQty += neededQty;

                    // Find shelf stock candidates (store area, non-staging)
                    List<StockOnHand> candidates = findShelfStockCandidates(product.getId(), item.getShelfLocationId());

                    if (candidates.isEmpty()) {
                        throw new IllegalStateException("Out of stock for product " + product.getSku() + " (" + product.getNameEn() + ") on store shelves");
                    }

                    int availableTotal = candidates.stream().mapToInt(s -> s.getQty() != null ? s.getQty() : 0).sum();
                    if (availableTotal < neededQty) {
                        throw new IllegalStateException("Insufficient shelf stock for " + product.getNameEn() + 
                                ". Requested: " + neededQty + ", Available on shelves: " + availableTotal);
                    }

                    // Deduct stock across candidate batches/locations using FEFO
                    for (StockOnHand stockCandidate : candidates) {
                        if (neededQty <= 0) break;

                        // Acquire row lock and fresh quantity
                        Optional<StockOnHand> lockedOpt = stockOnHandRepository.findForUpdateByProductAndLocationAndBatch(
                                product.getId(), stockCandidate.getLocation().getId(), stockCandidate.getBatchNo());
                        if (lockedOpt.isEmpty()) continue;

                        StockOnHand stock = lockedOpt.get();
                        int currentQty = stock.getQty() != null ? stock.getQty() : 0;
                        if (currentQty <= 0) continue;

                        int pickQty = Math.min(neededQty, currentQty);
                        int remainingQty = currentQty - pickQty;

                        // STRICT GUARD: Negative stock prevention
                        if (remainingQty < 0) {
                            throw new IllegalStateException("Negative stock violation prevented for product: " + product.getSku());
                        }

                        // Update stock on hand
                        stock.setQty(remainingQty);
                        stock.setUpdatedAt(LocalDateTime.now());
                        stockOnHandRepository.save(stock);

                        // Create SALE stock movement
                        StockMovement movement = new StockMovement();
                        movement.setId("mv-sale-" + UUID.randomUUID().toString().substring(0, 8));
                        movement.setProduct(product);
                        movement.setFromLocation(stock.getLocation());
                        movement.setToLocation(null);
                        movement.setQty(pickQty);
                        movement.setType("SALE");
                        movement.setRefDoc(refDoc);
                        movement.setBatchNo(stock.getBatchNo());
                        movement.setExpiryDate(stock.getExpiryDate());
                        movement.setReason("Sale order via " + (req.getOrderSource() != null ? req.getOrderSource() : "POS"));
                        movement.setUserId(req.getOperatorId() != null ? req.getOperatorId() : "POS System");
                        movement.setCreatedAt(LocalDateTime.now());

                        StockMovement savedMovement = stockMovementRepository.save(movement);
                        createdMovements.add(savedMovement);

                        // Add to pick list item
                        PickListItemDto pickItem = new PickListItemDto();
                        LocationCode loc = stock.getLocation();
                        pickItem.setWalkingSequence(loc.getWalkingSequence() != null ? loc.getWalkingSequence() : 9999);
                        pickItem.setProductId(product.getId());
                        pickItem.setProductName(product.getNameEn());
                        pickItem.setSku(product.getSku());
                        pickItem.setLocationId(loc.getId());
                        pickItem.setLocationCode(loc.getCode());
                        pickItem.setCanonicalCode(loc.getCanonicalCode());
                        pickItem.setStaffGuideName(loc.getStaffGuideName());
                        pickItem.setZone(loc.getZone());
                        pickItem.setAisle(loc.getAisle());
                        pickItem.setBay(loc.getBay());
                        pickItem.setShelf(loc.getShelf());
                        pickItem.setBatchNo(stock.getBatchNo());
                        pickItem.setExpiryDate(stock.getExpiryDate());
                        pickItem.setPickQty(pickQty);
                        pickItem.setTemperatureClass(loc.getTemperatureClass());

                        pickList.add(pickItem);
                        neededQty -= pickQty;
                    }

                    if (neededQty > 0) {
                        throw new IllegalStateException("Could not fulfill full quantity for " + product.getNameEn() + ". Short by: " + neededQty);
                    }
                }

                // Sort pick list strictly by walking path sequence ascending
                pickList.sort(Comparator.comparingInt(PickListItemDto::getWalkingSequence)
                        .thenComparing(PickListItemDto::getLocationCode));

                SaleOrderResponse res = new SaleOrderResponse();
                res.setRefDoc(refDoc);
                res.setStatus("COMPLETED");
                res.setIdempotentReplay(false);
                res.setMessage("Sale order processed successfully and stock deducted from shelves");
                res.setTotalItems(req.getItems().size());
                res.setTotalQty(totalQty);
                res.setPickList(pickList);
                res.setMovements(createdMovements.stream().map(StockMovementDto::fromEntity).collect(Collectors.toList()));

                return res;
            } finally {
                refDocLocks.remove(refDoc);
            }
        }
    }

    private Product findProduct(SaleOrderItemDto item) {
        if (item.getProductId() != null && !item.getProductId().trim().isEmpty()) {
            return productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found ID: " + item.getProductId()));
        }
        if (item.getSku() != null && !item.getSku().trim().isEmpty()) {
            return productRepository.findBySku(item.getSku().trim())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found SKU: " + item.getSku()));
        }
        throw new IllegalArgumentException("Must provide productId or sku for sale item");
    }

    /**
     * Find candidate shelf stock on hand ordered by Oldest-Expiry-First (FEFO).
     */
    private List<StockOnHand> findShelfStockCandidates(String productId, String preferredLocationId) {
        List<StockOnHand> allStock = stockOnHandRepository.findByProductId(productId);

        return allStock.stream()
                .filter(s -> s.getQty() != null && s.getQty() > 0)
                .filter(s -> {
                    LocationCode loc = s.getLocation();
                    if (loc == null) return false;
                    // Exclude staging and stock-room racks
                    if ("loc-staging-rcv".equals(loc.getId()) || "RECEIVING-STAGE".equalsIgnoreCase(loc.getCode())) {
                        return false;
                    }
                    String area = loc.getArea() != null ? loc.getArea().toUpperCase() : "STORE";
                    return !"STOCK_ROOM".equalsIgnoreCase(area) && !"WAREHOUSE".equalsIgnoreCase(area);
                })
                .sorted((a, b) -> {
                    // If preferred location is requested, place it first
                    if (preferredLocationId != null) {
                        boolean aMatch = preferredLocationId.equalsIgnoreCase(a.getLocation().getId()) || preferredLocationId.equalsIgnoreCase(a.getLocation().getCode());
                        boolean bMatch = preferredLocationId.equalsIgnoreCase(b.getLocation().getId()) || preferredLocationId.equalsIgnoreCase(b.getLocation().getCode());
                        if (aMatch && !bMatch) return -1;
                        if (!aMatch && bMatch) return 1;
                    }

                    // Oldest-expiry-first (FEFO)
                    String expA = a.getExpiryDate() != null ? a.getExpiryDate().trim() : "";
                    String expB = b.getExpiryDate() != null ? b.getExpiryDate().trim() : "";

                    if (!expA.isEmpty() && !expB.isEmpty()) {
                        int comp = expA.compareTo(expB);
                        if (comp != 0) return comp;
                    } else if (!expA.isEmpty()) {
                        return -1; // Has expiry comes before no expiry
                    } else if (!expB.isEmpty()) {
                        return 1;
                    }

                    // Secondary sort: walking path sequence
                    int seqA = a.getLocation().getWalkingSequence() != null ? a.getLocation().getWalkingSequence() : 9999;
                    int seqB = b.getLocation().getWalkingSequence() != null ? b.getLocation().getWalkingSequence() : 9999;
                    return Integer.compare(seqA, seqB);
                })
                .collect(Collectors.toList());
    }

    private SaleOrderResponse buildReplayResponse(String refDoc, List<StockMovement> movements) {
        List<PickListItemDto> pickList = movements.stream().map(m -> {
            PickListItemDto p = new PickListItemDto();
            LocationCode loc = m.getFromLocation();
            p.setWalkingSequence(loc != null && loc.getWalkingSequence() != null ? loc.getWalkingSequence() : 0);
            p.setProductId(m.getProduct() != null ? m.getProduct().getId() : null);
            p.setProductName(m.getProduct() != null ? m.getProduct().getNameEn() : null);
            p.setSku(m.getProduct() != null ? m.getProduct().getSku() : null);
            if (loc != null) {
                p.setLocationId(loc.getId());
                p.setLocationCode(loc.getCode());
                p.setCanonicalCode(loc.getCanonicalCode());
                p.setStaffGuideName(loc.getStaffGuideName());
                p.setZone(loc.getZone());
                p.setAisle(loc.getAisle());
                p.setBay(loc.getBay());
                p.setShelf(loc.getShelf());
                p.setTemperatureClass(loc.getTemperatureClass());
            }
            p.setBatchNo(m.getBatchNo());
            p.setExpiryDate(m.getExpiryDate());
            p.setPickQty(m.getQty() != null ? m.getQty() : 0);
            return p;
        }).sorted(Comparator.comparingInt(PickListItemDto::getWalkingSequence)).collect(Collectors.toList());

        int totalQty = movements.stream().mapToInt(m -> m.getQty() != null ? m.getQty() : 0).sum();

        SaleOrderResponse res = new SaleOrderResponse();
        res.setRefDoc(refDoc);
        res.setStatus("COMPLETED");
        res.setIdempotentReplay(true);
        res.setMessage("Order previously processed. Idempotent replay with cached pick list.");
        res.setTotalItems(pickList.size());
        res.setTotalQty(totalQty);
        res.setPickList(pickList);
        res.setMovements(movements.stream().map(StockMovementDto::fromEntity).collect(Collectors.toList()));
        return res;
    }
}
