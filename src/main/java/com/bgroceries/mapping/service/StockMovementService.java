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
    public StockMovement receive(ReceiveStockRequest req) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode toLocation = getLocationOrThrow(req.getLocationId());

        validateLocationActive(toLocation, "Destination");
        validateTemperatureClass(product, toLocation);

        // Update or create StockOnHand at destination
        StockOnHand soh = getOrCreateStockOnHand(product, toLocation, req.getBatchNo(), req.getExpiryDate());
        soh.setQty(soh.getQty() + req.getQty());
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
                req.getRefDoc(),
                req.getReason() != null ? req.getReason() : "Goods received",
                req.getUserId()
        );
        movement.setBatchNo(req.getBatchNo());
        movement.setExpiryDate(req.getExpiryDate());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * PUTAWAY: Moving received goods from receiving/staging to a target store shelf or warehouse rack.
     */
    @Transactional
    public StockMovement putAway(PutAwayStockRequest req) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode fromLocation = getLocationOrThrow(req.getFromLocationId());
        LocationCode toLocation = getLocationOrThrow(req.getToLocationId());

        validateLocationActive(fromLocation, "Source");
        validateLocationActive(toLocation, "Destination");
        validateTemperatureClass(product, toLocation);

        // Deduct from source
        deductStock(product, fromLocation, req.getBatchNo(), req.getQty());

        // Add to destination
        StockOnHand toSoh = getOrCreateStockOnHand(product, toLocation, req.getBatchNo(), null);
        toSoh.setQty(toSoh.getQty() + req.getQty());
        toSoh.setUpdatedAt(LocalDateTime.now());
        stockOnHandRepository.save(toSoh);

        // Append to ledger
        StockMovement movement = new StockMovement(
                generateMovementId(),
                product,
                fromLocation,
                toLocation,
                req.getQty(),
                StockMovement.MovementType.PUTAWAY.name(),
                req.getRefDoc(),
                req.getReason() != null ? req.getReason() : "Put away to location",
                req.getUserId()
        );
        movement.setBatchNo(req.getBatchNo());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * TRANSFER / REPLENISH: Moving stock between locations (e.g. Stock Room -> Main Store shelf).
     */
    @Transactional
    public StockMovement transfer(TransferStockRequest req) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = getProductOrThrow(req.getProductId());
        LocationCode fromLocation = getLocationOrThrow(req.getFromLocationId());
        LocationCode toLocation = getLocationOrThrow(req.getToLocationId());

        validateLocationActive(fromLocation, "Source");
        validateLocationActive(toLocation, "Destination");
        validateTemperatureClass(product, toLocation);

        // Deduct from source location
        deductStock(product, fromLocation, req.getBatchNo(), req.getQty());

        // Add to destination location
        StockOnHand toSoh = getOrCreateStockOnHand(product, toLocation, req.getBatchNo(), null);
        toSoh.setQty(toSoh.getQty() + req.getQty());
        toSoh.setUpdatedAt(LocalDateTime.now());
        stockOnHandRepository.save(toSoh);

        // Append to ledger
        String movType = req.getType() != null && !req.getType().trim().isEmpty()
                ? req.getType().toUpperCase().trim()
                : StockMovement.MovementType.TRANSFER.name();

        StockMovement movement = new StockMovement(
                generateMovementId(),
                product,
                fromLocation,
                toLocation,
                req.getQty(),
                movType,
                req.getRefDoc(),
                req.getReason() != null ? req.getReason() : "Internal location transfer",
                req.getUserId()
        );
        movement.setBatchNo(req.getBatchNo());
        StockMovement savedMovement = stockMovementRepository.save(movement);

        updateProductAggregateStock(product);
        return savedMovement;
    }

    /**
     * ADJUST: Cycle count or manual discrepancy correction at a location.
     */
    @Transactional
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
    public StockMovement damage(DamageStockRequest req) {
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
                StockMovement.MovementType.DAMAGE.name(),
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
        Page<StockOnHand> page;
        if (productId != null && !productId.trim().isEmpty() && locationId != null && !locationId.trim().isEmpty()) {
            page = stockOnHandRepository.findByProductIdAndLocationId(productId.trim(), locationId.trim(), pageable);
        } else if (productId != null && !productId.trim().isEmpty()) {
            page = stockOnHandRepository.findByProductId(productId.trim(), pageable);
        } else if (locationId != null && !locationId.trim().isEmpty()) {
            page = stockOnHandRepository.findByLocationId(locationId.trim(), pageable);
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
        String p = (productId != null && !productId.trim().isEmpty()) ? productId.trim() : null;
        String l = (locationId != null && !locationId.trim().isEmpty()) ? locationId.trim() : null;
        String t = (type != null && !type.trim().isEmpty()) ? type.toUpperCase().trim() : null;

        Page<StockMovement> page = stockMovementRepository.searchMovements(p, l, t, pageable);
        return page.map(StockMovementDto::fromEntity);
    }

    // --- Internal Helpers & Validations ---

    private void deductStock(Product product, LocationCode location, String batchNo, int qtyToDeduct) {
        Optional<StockOnHand> opt = stockOnHandRepository.findByProductAndLocationAndBatch(
                product.getId(), location.getId(), batchNo
        );

        if (opt.isEmpty() || opt.get().getQty() < qtyToDeduct) {
            int available = opt.map(StockOnHand::getQty).orElse(0);
            throw new IllegalStateException(String.format(
                    "Insufficient stock at location '%s' for product '%s' (%s): available %d, requested %d",
                    location.getCode(), product.getSku(), product.getNameEn(), available, qtyToDeduct
            ));
        }

        StockOnHand soh = opt.get();
        soh.setQty(soh.getQty() - qtyToDeduct);
        soh.setUpdatedAt(LocalDateTime.now());
        stockOnHandRepository.save(soh);
    }

    private StockOnHand getOrCreateStockOnHand(Product product, LocationCode location, String batchNo, String expiryDate) {
        return stockOnHandRepository.findByProductAndLocationAndBatch(product.getId(), location.getId(), batchNo)
                .orElseGet(() -> {
                    String id = "soh-" + UUID.randomUUID().toString();
                    return new StockOnHand(id, product, location, batchNo, expiryDate, 0);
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

    private Product getProductOrThrow(String productId) {
        return productRepository.findById(productId)
                .or(() -> productRepository.findBySku(productId))
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
    }

    private LocationCode getLocationOrThrow(String locationId) {
        return locationCodeRepository.findById(locationId)
                .or(() -> locationCodeRepository.findByCode(locationId))
                .or(() -> locationCodeRepository.findByFullCode(locationId))
                .orElseThrow(() -> new IllegalArgumentException("Location code not found: " + locationId));
    }

    private String generateMovementId() {
        return "mov-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6);
    }
}
