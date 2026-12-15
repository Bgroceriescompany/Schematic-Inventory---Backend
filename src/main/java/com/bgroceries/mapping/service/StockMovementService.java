package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.StockMovement;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.StockMovementRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class StockMovementService {

    private final StockOnHandRepository stockOnHandRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final LocationCodeRepository locationCodeRepository;

    public StockMovementService(StockOnHandRepository stockOnHandRepository,
                                StockMovementRepository stockMovementRepository,
                                ProductRepository productRepository,
                                LocationCodeRepository locationCodeRepository) {
        this.stockOnHandRepository = stockOnHandRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.locationCodeRepository = locationCodeRepository;
    }

    /**
     * RECEIVE: Incoming stock from external supplier or initial load into a location.
     */
    @Transactional
    @PreAuthorize("@stockLocationAccess.canManage(#p0.locationId)")
    public StockMovement receive(ReceiveStockRequest req) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode toLocation = getLocationOrThrow(req.getLocationId());

        validateLocationActive(toLocation, "Destination");
        validateTemperatureClass(product, toLocation);

        String receiptRef = req.getRefDoc() == null ? null : req.getRefDoc().trim();
        if (receiptRef != null && !receiptRef.isEmpty()) {
            var previous = stockMovementRepository.findByRefDocAndType(receiptRef, "RECEIVE").stream()
                    .filter(m -> m.getProduct().getId().equals(product.getId())).toList();
            if (!previous.isEmpty()) {
                StockMovement prior = previous.get(0);
                if (previous.size() != 1 || !prior.getToLocation().getId().equals(toLocation.getId())
                        || !prior.getQty().equals(req.getQty())
                        || !java.util.Objects.equals(normalizeBatch(prior.getBatchNo()), normalizeBatch(req.getBatchNo()))
                        || !java.util.Objects.equals(prior.getExpiryDate(), req.getExpiryDate())) {
                    throw new IllegalArgumentException("Receipt reference already used with different details");
                }
                return prior;
            }
        }

        // Update or create StockOnHand at destination
        StockOnHand soh = getOrCreateStockOnHand(product, toLocation, req.getBatchNo(), req.getExpiryDate());
        if (soh.getExpiryDate() != null && req.getExpiryDate() != null && !req.getExpiryDate().isBlank()
                && !soh.getExpiryDate().equals(req.getExpiryDate().trim())) {
            throw new IllegalArgumentException("Existing batch has a different expiry date; use the correct batch");
        }
        soh.setQty(Math.addExact(soh.getQty(), req.getQty()));
        if (req.getExpiryDate() != null && !req.getExpiryDate().trim().isEmpty()) {
            soh.setExpiryDate(req.getExpiryDate().trim());
        }
        soh.setUpdatedAt(LocalDateTime.now());
        stockOnHandRepository.save(soh);

        // Append to ledger
        StockMovement movement = new StockMovement(
                generateMovementId(),
                product,
                null,
                toLocation,
                req.getQty(),
                StockMovement.MovementType.RECEIVE.name(),
                receiptRef,
                req.getReason() != null ? req.getReason() : "Goods received",
                req.getUserId()
        );
        movement.setBatchNo(normalizeBatch(req.getBatchNo()));
        movement.setExpiryDate(req.getExpiryDate());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * PUTAWAY: Moving received goods from receiving/staging to a target store shelf or warehouse rack.
     */
    @Transactional
    @PreAuthorize("@stockLocationAccess.canTransfer(#p0.fromLocationId, #p0.toLocationId)")
    public StockMovement putAway(PutAwayStockRequest req) {
        TransferStockRequest transfer = new TransferStockRequest();
        transfer.setProductId(req.getProductId());
        transfer.setFromLocationId(req.getFromLocationId());
        transfer.setToLocationId(req.getToLocationId());
        transfer.setQty(req.getQty());
        transfer.setBatchNo(req.getBatchNo());
        transfer.setRefDoc(req.getRefDoc());
        transfer.setReason(req.getReason());
        transfer.setUserId(req.getUserId());
        return moveStock(transfer, "PUTAWAY");
    }

    /**
     * TRANSFER / REPLENISH: Moving stock between locations (e.g. Stock Room -> Main Store shelf).
     */
    @Transactional
    @PreAuthorize("@stockLocationAccess.canTransfer(#p0.fromLocationId, #p0.toLocationId)")
    public StockMovement transfer(TransferStockRequest req) {
        String type = req.getType().trim().toUpperCase();
        if (!"TRANSFER".equals(type) && !"REPLENISH".equals(type)) {
            throw new IllegalArgumentException("Movement type must be TRANSFER or REPLENISH");
        }
        return moveStock(req, type);
    }

    @Transactional
    @PreAuthorize("@stockLocationAccess.canTransferBatch(#p0)")
    public java.util.List<StockMovement> transferBatch(java.util.List<TransferStockRequest> requests) {
        if (requests == null || requests.isEmpty() || requests.size() > 200) {
            throw new IllegalArgumentException("Select between 1 and 200 products");
        }
        var ids = new java.util.HashSet<String>();
        TransferStockRequest first = requests.get(0);
        if (first == null || first.getRefDoc() == null || first.getRefDoc().isBlank()) {
            throw new IllegalArgumentException("A transfer reference is required");
        }
        for (var req : requests) {
            if (req == null || req.getProductId() == null || !ids.add(req.getProductId())
                    || req.getQty() == null || req.getQty() <= 0
                    || !java.util.Objects.equals(first.getFromLocationId(), req.getFromLocationId())
                    || !java.util.Objects.equals(first.getToLocationId(), req.getToLocationId())
                    || !first.getRefDoc().equals(req.getRefDoc())) {
                throw new IllegalArgumentException("Each product needs a positive quantity and the same route and reference; duplicate products are not allowed");
            }
        }
        // Stable lock order prevents batch transfers from locking products in opposite orders.
        var ordered = requests.stream().sorted(java.util.Comparator.comparing(TransferStockRequest::getProductId)).toList();
        ordered.forEach(req -> getProductOrThrow(req.getProductId()));
        var result = new java.util.ArrayList<StockMovement>();
        for (var req : ordered) result.add(transfer(req));
        // Any line failure rolls back every source, destination and ledger write.
        return result;
    }

    private StockMovement moveStock(TransferStockRequest req, String movType) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode fromLocation = getLocationOrThrow(req.getFromLocationId());
        LocationCode toLocation = getLocationOrThrow(req.getToLocationId());

        validateLocationActive(fromLocation, "Source");
        validateLocationActive(toLocation, "Destination");
        validateTemperatureClass(product, toLocation);

        if (fromLocation.getId().equals(toLocation.getId())) {
            throw new IllegalArgumentException("Source and destination must be different locations");
        }
        String sourceArea = flowArea(fromLocation);
        String destinationArea = flowArea(toLocation);
        boolean validRoute = ("RECEIVING".equals(sourceArea) && "WAREHOUSE".equals(destinationArea))
                || ("WAREHOUSE".equals(sourceArea) && "STOCK_ROOM".equals(destinationArea))
                || ("STOCK_ROOM".equals(sourceArea) && "STORE".equals(destinationArea));
        if (!validRoute) {
            throw new IllegalArgumentException("Stock must follow Receive Stage → Warehouse → Stock Room → Main Store");
        }
        String batch = normalizeBatch(req.getBatchNo());
        String ref = req.getRefDoc() == null ? null : req.getRefDoc().trim();
        if (ref != null && !ref.isEmpty()) {
            var previous = stockMovementRepository.findByRefDocAndType(ref, movType).stream()
                    .filter(m -> m.getProduct().getId().equals(product.getId())).toList();
            if (!previous.isEmpty()) {
                boolean same = previous.stream().allMatch(m -> m.getFromLocation().getId().equals(fromLocation.getId())
                        && m.getToLocation().getId().equals(toLocation.getId())
                        && (batch == null || batch.equals(m.getBatchNo())));
                if (!same || previous.stream().mapToLong(StockMovement::getQty).sum() != req.getQty()) {
                    throw new IllegalArgumentException("Transfer reference already used with different details");
                }
                return previous.get(0); // Retry after a lost response: never deduct twice.
            }
        }
        var sources = stockOnHandRepository.findForUpdateByProductAndLocation(product.getId(), fromLocation.getId())
                .stream().filter(row -> batch == null || batch.equals(row.getBatchNo()))
                .filter(row -> row.getQty() != null && row.getQty() > 0)
                .sorted(java.util.Comparator.comparing(StockOnHand::getExpiryDate,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()))
                        .thenComparing(StockOnHand::getId)).toList();
        long available = sources.stream().mapToLong(StockOnHand::getQty).sum();
        if (available < req.getQty()) {
            throw new IllegalStateException("Insufficient stock at source: available " + available + ", requested " + req.getQty());
        }
        // Keep the original batch and expiry at the destination. Preflight every addition before writing.
        int remaining = req.getQty();
        var targets = new java.util.ArrayList<StockOnHand>();
        var amounts = new java.util.ArrayList<Integer>();
        for (StockOnHand source : sources) {
            if (remaining == 0) break;
            int amount = Math.min(source.getQty(), remaining);
            StockOnHand target = getOrCreateStockOnHand(product, toLocation, source.getBatchNo(), source.getExpiryDate());
            Math.addExact(target.getQty(), amount);
            if (target.getExpiryDate() != null && source.getExpiryDate() != null
                    && !target.getExpiryDate().equals(source.getExpiryDate())) {
                throw new IllegalArgumentException("Batch expiry differs at destination; verify the batch before transferring");
            }
            targets.add(target);
            amounts.add(amount);
            remaining -= amount;
        }
        StockMovement firstMovement = null;
        for (int i = 0; i < targets.size(); i++) {
            StockOnHand source = sources.get(i);
            StockOnHand target = targets.get(i);
            int amount = amounts.get(i);
            source.setQty(source.getQty() - amount);
            source.setUpdatedAt(LocalDateTime.now());
            target.setQty(Math.addExact(target.getQty(), amount));
            if (target.getExpiryDate() == null) target.setExpiryDate(source.getExpiryDate());
            target.setUpdatedAt(LocalDateTime.now());
            stockOnHandRepository.save(source);
            stockOnHandRepository.save(target);
            StockMovement movement = new StockMovement(generateMovementId(), product, fromLocation, toLocation,
                    amount, movType, ref, req.getReason() != null ? req.getReason() : "Internal location transfer", req.getUserId());
            movement.setBatchNo(source.getBatchNo());
            movement.setExpiryDate(source.getExpiryDate());
            StockMovement saved = stockMovementRepository.save(movement);
            if (firstMovement == null) firstMovement = saved;
        }
        updateProductAggregateStock(product);
        return firstMovement;
    }

    /**
     * ADJUST: Cycle count or manual discrepancy correction at a location.
     */
    @Transactional
    @PreAuthorize("@stockLocationAccess.canManage(#p0.locationId)")
    public StockMovement adjust(AdjustStockRequest req) {
        if (req.getNewQty() == null || req.getNewQty() < 0) {
            throw new IllegalArgumentException("New quantity cannot be negative");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode location = getLocationOrThrow(req.getLocationId());

        validateLocationActive(location, "Target");

        StockOnHand soh = getOrCreateStockOnHand(product, location, req.getBatchNo(), null);
        int currentQty = soh.getQty();
        int delta = req.getNewQty() - currentQty;

        if (delta == 0) {
            return null; // No movement needed
        }

        soh.setQty(req.getNewQty());
        soh.setUpdatedAt(LocalDateTime.now());
        stockOnHandRepository.save(soh);

        LocationCode fromLoc = delta < 0 ? location : null;
        LocationCode toLoc = delta > 0 ? location : null;

        StockMovement movement = new StockMovement(
                generateMovementId(),
                product,
                fromLoc,
                toLoc,
                Math.abs(delta),
                StockMovement.MovementType.ADJUST.name(),
                req.getRefDoc(),
                req.getReason() != null ? req.getReason() : "Stock count adjustment",
                req.getUserId()
        );
        movement.setBatchNo(req.getBatchNo());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * DAMAGE: Write-off damaged, spoiled, or expired goods.
     */
    @Transactional
    @PreAuthorize("@stockLocationAccess.canDeduct(#p0.locationId)")
    public StockMovement damage(DamageStockRequest req) {
        return deductFromLocation(req, StockMovement.MovementType.DAMAGE.name());
    }

    @Transactional
    @PreAuthorize("@stockLocationAccess.canDeduct(#p0.locationId)")
    public StockMovement deduct(DamageStockRequest req) {
        return deductFromLocation(req, StockMovement.MovementType.ISSUE.name());
    }

    @Transactional
    @PreAuthorize("@stockLocationAccess.canDeductBatch(#p0)")
    public java.util.List<StockMovement> deductBatch(java.util.List<DamageStockRequest> requests, boolean writeOff) {
        if (requests == null || requests.isEmpty() || requests.size() > 200) throw new IllegalArgumentException("Select between 1 and 200 products");
        var first = requests.get(0);
        if (first == null || first.getRefDoc() == null || first.getRefDoc().isBlank()) throw new IllegalArgumentException("A deduction reference is required");
        var ids = new java.util.HashSet<String>();
        for (var req : requests) {
            if (req == null || req.getProductId() == null || req.getProductId().isBlank() || !ids.add(req.getProductId())
                    || req.getQty() == null || req.getQty() <= 0 || req.getBatchNo() != null
                    || !java.util.Objects.equals(first.getLocationId(), req.getLocationId())
                    || !first.getRefDoc().equals(req.getRefDoc())) throw new IllegalArgumentException("Use unique products, positive whole quantities, one location and one reference");
        }
        var location = getLocationOrThrow(first.getLocationId());
        validateLocationActive(location, "Source");
        var ordered = requests.stream().sorted(java.util.Comparator.comparing(DamageStockRequest::getProductId)).toList();
        var locked = new java.util.LinkedHashMap<String, Product>();
        ordered.forEach(req -> locked.put(req.getProductId(), getProductOrThrow(req.getProductId())));
        if (locked.values().stream().map(Product::getId).distinct().count() != requests.size()) throw new IllegalArgumentException("Duplicate products are not allowed");
        String type = writeOff ? "DAMAGE" : "ISSUE";
        var previous = stockMovementRepository.findByRefDoc(first.getRefDoc());
        if (!previous.isEmpty()) {
            boolean same = previous.size() == ordered.size() && ordered.stream().allMatch(req -> previous.stream().anyMatch(m ->
                    type.equals(m.getType()) && m.getProduct().getId().equals(locked.get(req.getProductId()).getId())
                    && m.getFromLocation().getId().equals(location.getId()) && java.util.Objects.equals(m.getQty(), req.getQty())));
            if (!same) throw new IllegalArgumentException("This reference was already used for a different deduction");
            return previous;
        }
        // Check and lock every line before changing any stock. The transaction also rolls back write failures.
        for (var req : ordered) {
            var product = locked.get(req.getProductId());
            long available = stockOnHandRepository.findForUpdateByProductAndLocation(product.getId(), location.getId())
                    .stream().mapToLong(row -> row.getQty() == null ? 0 : row.getQty()).sum();
            if (req.getQty() > available) throw new IllegalArgumentException("Insufficient stock for " + product.getSku() + ": " + available + " available at this location");
        }
        var result = new java.util.ArrayList<StockMovement>();
        for (var req : ordered) result.add(deductFromLocation(req, type));
        return result;
    }

    private StockMovement deductFromLocation(DamageStockRequest req, String movementType) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode location = getLocationOrThrow(req.getLocationId());

        validateLocationActive(location, "Target");

        // Deduct from location
        deductStock(product, location, req.getBatchNo(), req.getQty());

        StockMovement movement = new StockMovement(
                generateMovementId(),
                product,
                location,
                null,
                req.getQty(),
                movementType,
                req.getRefDoc(),
                req.getReason() != null ? req.getReason() : "Damaged / expired write-off",
                req.getUserId()
        );
        movement.setBatchNo(req.getBatchNo());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * Queries StockOnHand with optional filters and pagination.
     */
    @Transactional(readOnly = true)
    public Page<StockOnHandDto> getStockOnHand(String productId, String locationId, Pageable pageable) {
        String resolvedProdId = resolveProductId(productId);
        String resolvedLocId = resolveLocationId(locationId);

        Page<StockOnHand> page;
        if (resolvedProdId != null && resolvedLocId != null) {
            page = stockOnHandRepository.findByProductIdAndLocationId(resolvedProdId, resolvedLocId, pageable);
        } else if (resolvedProdId != null) {
            page = stockOnHandRepository.findByProductId(resolvedProdId, pageable);
        } else if (resolvedLocId != null) {
            page = stockOnHandRepository.findByLocationId(resolvedLocId, pageable);
        } else {
            page = stockOnHandRepository.findAll(pageable);
        }
        return page.map(StockOnHandDto::fromEntity);
    }

    /**
     * Queries StockMovements with optional filters and pagination.
     */
    @Transactional(readOnly = true)
    public Page<StockMovementDto> getMovements(String productId, String locationId, String type, Pageable pageable) {
        String p = resolveProductId(productId);
        String l = resolveLocationId(locationId);
        String t = (type != null && !type.trim().isEmpty()) ? type.toUpperCase().trim() : null;

        Page<StockMovement> page = stockMovementRepository.searchMovements(p, l, t, pageable);
        return page.map(StockMovementDto::fromEntity);
    }

    // --- Internal Helpers & Validations ---

    private void deductStock(Product product, LocationCode location, String batchNo, int qtyToDeduct) {
        Optional<StockOnHand> exactOpt = stockOnHandRepository.findForUpdateByProductAndLocationAndBatch(
                product.getId(), location.getId(), normalizeBatch(batchNo)
        );

        if (exactOpt.isPresent() && exactOpt.get().getQty() >= qtyToDeduct) {
            StockOnHand soh = exactOpt.get();
            soh.setQty(soh.getQty() - qtyToDeduct);
            soh.setUpdatedAt(LocalDateTime.now());
            stockOnHandRepository.save(soh);
            return;
        }

        if (normalizeBatch(batchNo) != null) {
            throw new IllegalStateException("Insufficient stock in the selected batch");
        }

        // Fallback: deduct across all available StockOnHand batches at this location
        java.util.List<StockOnHand> allAtLoc = stockOnHandRepository.findForUpdateByProductAndLocation(
                product.getId(), location.getId()
        );
        int totalAvailable = allAtLoc.stream().mapToInt(s -> s.getQty() != null ? s.getQty() : 0).sum();

        if (totalAvailable < qtyToDeduct) {
            throw new IllegalStateException(String.format(
                    "Insufficient stock at location '%s' for product '%s' (%s): available %d, requested %d",
                    location.getCode(), product.getSku(), product.getNameEn(), totalAvailable, qtyToDeduct
            ));
        }

        int remaining = qtyToDeduct;
        if (exactOpt.isPresent() && exactOpt.get().getQty() > 0) {
            StockOnHand exact = exactOpt.get();
            int take = Math.min(exact.getQty(), remaining);
            exact.setQty(exact.getQty() - take);
            exact.setUpdatedAt(LocalDateTime.now());
            stockOnHandRepository.save(exact);
            remaining -= take;
        }

        for (StockOnHand soh : allAtLoc) {
            if (remaining <= 0) break;
            if (exactOpt.isPresent() && soh.getId().equals(exactOpt.get().getId())) continue;
            int avail = soh.getQty() != null ? soh.getQty() : 0;
            if (avail <= 0) continue;
            int take = Math.min(avail, remaining);
            soh.setQty(avail - take);
            soh.setUpdatedAt(LocalDateTime.now());
            stockOnHandRepository.save(soh);
            remaining -= take;
        }
    }

    @Transactional
    @PreAuthorize("@stockLocationAccess.canManage(#p0.id)")
    public long evacuateDeletedLocation(LocationCode source) {
        var rows = stockOnHandRepository.findForUpdateByLocationId(source.getId());
        if (rows.stream().anyMatch(row -> row.getQty() == null || row.getQty() < 0)) throw new IllegalArgumentException("Resolve invalid stock balances before deleting this location.");
        if (rows.stream().noneMatch(row -> row.getQty() > 0)) return 0;
        if ("RECEIVING".equals(flowArea(source))) throw new IllegalArgumentException("Receiving Stage cannot be deleted while it holds stock.");
        LocationCode target = locationCodeRepository.findById("loc-staging-rcv")
                .or(() -> locationCodeRepository.findByCode("BG01-SR-RCV-A-B01-A"))
                .or(() -> locationCodeRepository.findByCode("RECEIVING-STAGE"))
                .orElseThrow(() -> new IllegalArgumentException("Receiving Stage is missing. Create it before deleting an occupied location."));
        validateLocationActive(target, "Receiving Stage");
        long total = 0;
        Object principal = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null
                : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String actor = principal instanceof com.bgroceries.mapping.entity.User user ? String.valueOf(user.getId()) : null;
        for (var row : rows) {
            if (row.getQty() == 0) continue;
            var destination = getOrCreateStockOnHand(row.getProduct(), target, row.getBatchNo(), row.getExpiryDate());
            if (!java.util.Objects.equals(destination.getExpiryDate(), row.getExpiryDate())) throw new IllegalArgumentException("Receiving Stage has a conflicting expiry for this batch. Resolve it before deleting.");
            int qty = row.getQty();
            destination.setQty(Math.addExact(destination.getQty(), qty));
            destination.setUpdatedAt(LocalDateTime.now());
            stockOnHandRepository.save(destination);
            row.setQty(0); row.setUpdatedAt(LocalDateTime.now()); stockOnHandRepository.save(row);
            var movement = new StockMovement(generateMovementId(), row.getProduct(), source, target, qty, "TRANSFER",
                    "DELETE-LOCATION-" + source.getId(), "Delete location: products automatically transferred to Receiving Stage from " + source.getCode(), actor);
            movement.setBatchNo(row.getBatchNo()); movement.setExpiryDate(row.getExpiryDate());
            stockMovementRepository.save(movement);
            total += qty;
        }
        stockOnHandRepository.flush();
        return total;
    }

    private String flowArea(LocationCode location) {
        if ("loc-staging-rcv".equals(location.getId())
                || "RECEIVING-STAGE".equalsIgnoreCase(location.getCode())
                || "BG01-SR-RCV-A-B01-A".equalsIgnoreCase(location.getCode())) return "RECEIVING";
        return location.getArea().toUpperCase(java.util.Locale.ROOT);
    }

    private String normalizeBatch(String batch) {
        return batch == null || batch.trim().isEmpty() ? null : batch.trim();
    }

    private StockOnHand getOrCreateStockOnHand(Product product, LocationCode location, String batchNo, String expiryDate) {
        return stockOnHandRepository.findForUpdateByProductAndLocationAndBatch(product.getId(), location.getId(), normalizeBatch(batchNo))
                .orElseGet(() -> {
                    String id = "soh-" + UUID.randomUUID().toString();
                    return new StockOnHand(id, product, location, normalizeBatch(batchNo), expiryDate, 0);
                });
    }

    private void validateLocationActive(LocationCode location, String role) {
        if (location.getStatus() != null && !"ACTIVE".equalsIgnoreCase(location.getStatus().trim())) {
            throw new IllegalStateException(String.format(
                    "%s location '%s' is not ACTIVE (status: %s)",
                    role, location.getCode(), location.getStatus()
            ));
        }
    }

    private void validateTemperatureClass(Product product, LocationCode location) {
        String pTemp = product.getTemperatureClass();
        String lTemp = location.getTemperatureClass();

        if (pTemp == null || pTemp.trim().isEmpty() || "AMBIENT".equalsIgnoreCase(pTemp)) {
            return; // Ambient products can generally sit anywhere unless specified
        }

        if (lTemp != null && !lTemp.trim().isEmpty()) {
            if (!pTemp.equalsIgnoreCase(lTemp)) {
                throw new IllegalArgumentException(String.format(
                        "Temperature class mismatch: Cannot store '%s' product (%s) into '%s' location '%s'",
                        pTemp, product.getNameEn(), lTemp, location.getCode()
                ));
            }
        }
    }

    private void updateProductAggregateStock(Product product) {
        Integer totalQty = stockOnHandRepository.sumQtyByProductId(product.getId());
        product.setStockQty(totalQty != null ? totalQty : 0);
        productRepository.save(product);
    }

    private String resolveProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) return null;
        String clean = productId.trim();
        return productRepository.findById(clean)
                .or(() -> productRepository.findBySku(clean))
                .or(() -> productRepository.findByBarcode(clean))
                .map(Product::getId)
                .orElse(clean);
    }

    private String resolveLocationId(String locationId) {
        if (locationId == null || locationId.trim().isEmpty()) return null;
        String clean = locationId.trim();
        return locationCodeRepository.findById(clean)
                .or(() -> locationCodeRepository.findByCode(clean))
                .or(() -> locationCodeRepository.findByCodeIgnoreCase(clean))
                .or(() -> locationCodeRepository.findByFullCode(clean))
                .or(() -> locationCodeRepository.findByCanonicalCodeIgnoreCase(clean))
                .map(LocationCode::getId)
                .orElse(clean);
    }

    private Product getProductOrThrow(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID is required");
        }
        String clean = productId.trim();
        return productRepository.findById(clean)
                .or(() -> productRepository.findBySku(clean))
                .or(() -> productRepository.findByBarcode(clean))
                .map(p -> productRepository.findForUpdateById(p.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId)))
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
    }

    private LocationCode getLocationOrThrow(String locationId) {
        if (locationId == null || locationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Location ID is required");
        }
        String clean = locationId.trim();
        return locationCodeRepository.findById(clean)
                .or(() -> locationCodeRepository.findByCode(clean))
                .or(() -> locationCodeRepository.findByCodeIgnoreCase(clean))
                .or(() -> locationCodeRepository.findByFullCode(clean))
                .or(() -> locationCodeRepository.findByCanonicalCodeIgnoreCase(clean))
                .orElseThrow(() -> new IllegalArgumentException("Location code not found: " + locationId));
    }

    private String generateMovementId() {
        return "mov-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6);
    }
}
