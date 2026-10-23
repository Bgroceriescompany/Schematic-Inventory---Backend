package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.PlanogramAssignment;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.PlanogramAssignmentRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlanogramAssignmentService {

    private final PlanogramAssignmentRepository planogramAssignmentRepository;
    private final ProductRepository productRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final StockOnHandRepository stockOnHandRepository;

    public PlanogramAssignmentService(
            PlanogramAssignmentRepository planogramAssignmentRepository,
            ProductRepository productRepository,
            LocationCodeRepository locationCodeRepository,
            StockOnHandRepository stockOnHandRepository) {
        this.planogramAssignmentRepository = planogramAssignmentRepository;
        this.productRepository = productRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.stockOnHandRepository = stockOnHandRepository;
    }

    @Transactional(readOnly = true)
    public List<PlanogramAssignmentDto> getAssignments(String locationId, String productId, Boolean activeOnly) {
        LocalDateTime now = LocalDateTime.now();
        List<PlanogramAssignment> list;

        if (locationId != null && !locationId.trim().isEmpty()) {
            if (Boolean.TRUE.equals(activeOnly)) {
                list = planogramAssignmentRepository.findActiveByLocation(locationId.trim(), now);
            } else {
                list = planogramAssignmentRepository.findByLocationId(locationId.trim());
            }
        } else if (productId != null && !productId.trim().isEmpty()) {
            if (Boolean.TRUE.equals(activeOnly)) {
                list = planogramAssignmentRepository.findActiveByProduct(productId.trim(), now);
            } else {
                list = planogramAssignmentRepository.findByProductId(productId.trim());
            }
        } else {
            if (Boolean.TRUE.equals(activeOnly)) {
                list = planogramAssignmentRepository.findAllActiveStoreAssignments(now);
            } else {
                list = planogramAssignmentRepository.findAll();
            }
        }

        return list.stream().map(PlanogramAssignmentDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public PlanogramAssignmentDto createAssignment(CreatePlanogramAssignmentRequest req) {
        Product product = productRepository.findById(req.getProductId().trim())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + req.getProductId()));

        LocationCode location = locationCodeRepository.findById(req.getLocationId().trim())
                .or(() -> locationCodeRepository.findByCode(req.getLocationId().trim()))
                .or(() -> locationCodeRepository.findByFullCode(req.getLocationId().trim()))
                .orElseThrow(() -> new IllegalArgumentException("Location not found: " + req.getLocationId()));

        if (!"STORE".equalsIgnoreCase(location.getArea())) {
            throw new IllegalArgumentException("Planogram assignment can only be made to STORE floor locations, not " + location.getArea());
        }

        LocalDateTime validFrom = req.getValidFrom() != null ? req.getValidFrom() : LocalDateTime.now();
        LocalDateTime validTo = req.getValidTo();

        if (validTo != null && validFrom.isAfter(validTo)) {
            throw new IllegalArgumentException("validFrom (" + validFrom + ") cannot be after validTo (" + validTo + ")");
        }

        // Check overlapping validity for the same product and location
        List<PlanogramAssignment> existing = planogramAssignmentRepository.findByLocationIdAndProductId(location.getId(), product.getId());
        LocalDateTime reqFrom = validFrom;
        LocalDateTime reqTo = validTo != null ? validTo : LocalDateTime.of(2099, 12, 31, 23, 59, 59);
        boolean hasOverlap = existing.stream().anyMatch(pa -> {
            LocalDateTime paFrom = pa.getValidFrom() != null ? pa.getValidFrom() : LocalDateTime.MIN;
            LocalDateTime paTo = pa.getValidTo() != null ? pa.getValidTo() : LocalDateTime.of(2099, 12, 31, 23, 59, 59);
            return reqFrom.isBefore(paTo) && reqTo.isAfter(paFrom);
        });

        if (hasOverlap) {
            throw new IllegalStateException("Overlapping planogram assignment exists for product " + product.getSku() +
                    " at location " + location.getCode() + " during " + validFrom + " to " + (validTo != null ? validTo : "indefinite"));
        }

        PlanogramAssignment pa = new PlanogramAssignment();
        pa.setId("PGA-" + UUID.randomUUID().toString());
        pa.setProduct(product);
        pa.setLocation(location);
        pa.setFacings(req.getFacings() != null && req.getFacings() >= 1 ? req.getFacings() : 1);
        pa.setMinQty(req.getMinQty() != null && req.getMinQty() >= 0 ? req.getMinQty() : 5);
        pa.setMaxQty(req.getMaxQty() != null && req.getMaxQty() >= pa.getMinQty() ? req.getMaxQty() : Math.max(pa.getMinQty() * 2, 20));
        pa.setIsPrimary(req.getIsPrimary() != null ? req.getIsPrimary() : true);
        pa.setValidFrom(validFrom);
        pa.setValidTo(validTo);

        PlanogramAssignment saved = planogramAssignmentRepository.save(pa);
        return PlanogramAssignmentDto.fromEntity(saved);
    }

    @Transactional
    public PlanogramAssignmentDto updateAssignment(String id, UpdatePlanogramAssignmentRequest req) {
        PlanogramAssignment pa = planogramAssignmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Planogram assignment not found: " + id));

        LocalDateTime validFrom = req.getValidFrom() != null ? req.getValidFrom() : pa.getValidFrom();
        LocalDateTime validTo = req.getValidTo() != null ? req.getValidTo() : pa.getValidTo();

        if (validTo != null && validFrom.isAfter(validTo)) {
            throw new IllegalArgumentException("validFrom cannot be after validTo");
        }

        // Check overlapping excluding this id
        List<PlanogramAssignment> existing = planogramAssignmentRepository.findByLocationIdAndProductId(pa.getLocation().getId(), pa.getProduct().getId());
        LocalDateTime reqFrom = validFrom;
        LocalDateTime reqTo = validTo != null ? validTo : LocalDateTime.of(2099, 12, 31, 23, 59, 59);
        boolean hasOverlap = existing.stream().anyMatch(other -> {
            if (other.getId().equals(id)) return false;
            LocalDateTime otherFrom = other.getValidFrom() != null ? other.getValidFrom() : LocalDateTime.MIN;
            LocalDateTime otherTo = other.getValidTo() != null ? other.getValidTo() : LocalDateTime.of(2099, 12, 31, 23, 59, 59);
            return reqFrom.isBefore(otherTo) && reqTo.isAfter(otherFrom);
        });

        if (hasOverlap) {
            throw new IllegalStateException("Update causes overlapping validity for product " + pa.getProduct().getSku() +
                    " at location " + pa.getLocation().getCode());
        }

        if (req.getFacings() != null && req.getFacings() >= 1) pa.setFacings(req.getFacings());
        if (req.getMinQty() != null && req.getMinQty() >= 0) pa.setMinQty(req.getMinQty());
        if (req.getMaxQty() != null) pa.setMaxQty(req.getMaxQty());
        if (req.getIsPrimary() != null) pa.setIsPrimary(req.getIsPrimary());
        if (req.getValidFrom() != null) pa.setValidFrom(req.getValidFrom());
        if (req.getValidTo() != null) pa.setValidTo(req.getValidTo());

        PlanogramAssignment updated = planogramAssignmentRepository.save(pa);
        return PlanogramAssignmentDto.fromEntity(updated);
    }

    @Transactional
    public void deleteAssignment(String id) {
        if (!planogramAssignmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Planogram assignment not found: " + id);
        }
        planogramAssignmentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PlanogramGridDto getGrid(String zone, String aisle) {
        LocalDateTime now = LocalDateTime.now();
        List<LocationCode> locs = locationCodeRepository.findAll().stream()
                .filter(l -> "STORE".equalsIgnoreCase(l.getArea()))
                .filter(l -> zone == null || zone.trim().isEmpty() || zone.equalsIgnoreCase(l.getZone()))
                .filter(l -> aisle == null || aisle.trim().isEmpty() || aisle.equalsIgnoreCase(l.getAisle()))
                .collect(Collectors.toList());

        Set<String> bays = new TreeSet<>();
        Set<String> levels = new TreeSet<>();
        Map<String, List<PlanogramAssignmentDto>> slots = new HashMap<>();
        Map<String, Integer> stockMap = new HashMap<>();

        for (LocationCode loc : locs) {
            String bay = loc.getBay() != null && !loc.getBay().trim().isEmpty() ? loc.getBay().trim() : "01";
            String shelf = loc.getShelf() != null && !loc.getShelf().trim().isEmpty() ? loc.getShelf().trim() : "01";
            bays.add(bay);
            levels.add(shelf);

            String slotKey = bay + "_" + shelf;
            List<PlanogramAssignment> activeAssignments = planogramAssignmentRepository.findActiveByLocation(loc.getId(), now);
            List<PlanogramAssignmentDto> dtos = activeAssignments.stream()
                    .map(PlanogramAssignmentDto::fromEntity)
                    .collect(Collectors.toList());

            slots.computeIfAbsent(slotKey, k -> new ArrayList<>()).addAll(dtos);

            // Live shelf stock for location
            List<StockOnHand> sohList = stockOnHandRepository.findByLocationId(loc.getId());
            int totalQty = sohList.stream().mapToInt(StockOnHand::getQty).sum();
            stockMap.put(loc.getId(), totalQty);
            stockMap.put(loc.getCode(), totalQty);
            stockMap.put(slotKey, totalQty);
        }

        PlanogramGridDto grid = new PlanogramGridDto();
        grid.setZone(zone != null ? zone : "ALL");
        grid.setAisle(aisle != null ? aisle : "ALL");
        grid.setBays(new ArrayList<>(bays));
        grid.setLevels(new ArrayList<>(levels));
        grid.setSlots(slots);
        grid.setShelfStockMap(stockMap);
        return grid;
    }

    @Transactional(readOnly = true)
    public List<Product> getUnassignedProducts() {
        LocalDateTime now = LocalDateTime.now();
        List<String> unassignedIds = planogramAssignmentRepository.findProductIdsWithoutStoreAssignment(now);
        return productRepository.findAllById(unassignedIds);
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getEmptyLocations() {
        LocalDateTime now = LocalDateTime.now();
        List<String> emptyLocIds = planogramAssignmentRepository.findStoreLocationIdsWithoutAssignment(now);
        return locationCodeRepository.findAllById(emptyLocIds);
    }
}
