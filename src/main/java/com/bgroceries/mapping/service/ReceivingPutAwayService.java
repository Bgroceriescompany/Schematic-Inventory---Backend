package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReceivingPutAwayService {

    public static final String STAGING_LOCATION_ID = "loc-staging-rcv";
    public static final String STAGING_LOCATION_CODE = "RECEIVING-STAGE";

    private final StockMovementService stockMovementService;
    private final StockOnHandRepository stockOnHandRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final ProductRepository productRepository;
    private final PlanogramAssignmentRepository planogramAssignmentRepository;

    public ReceivingPutAwayService(StockMovementService stockMovementService,
                                  StockOnHandRepository stockOnHandRepository,
                                  LocationCodeRepository locationCodeRepository,
                                  ProductRepository productRepository,
                                  PlanogramAssignmentRepository planogramAssignmentRepository) {
        this.stockMovementService = stockMovementService;
        this.stockOnHandRepository = stockOnHandRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.productRepository = productRepository;
        this.planogramAssignmentRepository = planogramAssignmentRepository;
    }

    /**
     * Scan product, quantity, batch, expiry -> RECEIVE into RECEIVING staging location.
     */
    @Transactional
    public StockMovementDto receiveIntoStaging(ReceiveStagingRequest req) {
        if (req.getQty() == null || req.getQty() <= 0) {
            throw new IllegalArgumentException("Received quantity must be greater than 0");
        }
        LocationCode stagingLoc = getOrCreateStagingLocation();

        ReceiveStockRequest rcvReq = new ReceiveStockRequest();
        rcvReq.setProductId(req.getProductId());
        rcvReq.setLocationId(stagingLoc.getId());
        rcvReq.setQty(req.getQty());
        rcvReq.setBatchNo(req.getBatchNo());
        rcvReq.setExpiryDate(req.getExpiryDate());
        rcvReq.setRefDoc(req.getRefDoc() != null ? req.getRefDoc() : "RCV-STAGE-" + System.currentTimeMillis());
        rcvReq.setReason(req.getReason() != null ? req.getReason() : "Goods received into staging location");
        rcvReq.setUserId(req.getUserId());

        StockMovement movement = stockMovementService.receive(rcvReq);
        return StockMovementDto.fromEntity(movement);
    }

    /**
     * Get all active inventory currently waiting in the staging area.
     */
    @Transactional
    public List<StockMovementDto> receiveBatchIntoStaging(List<ReceiveStagingRequest> requests) {
        if (requests == null || requests.isEmpty()) throw new IllegalArgumentException("Add at least one product");
        Set<String> products = new HashSet<>();
        for (ReceiveStagingRequest request : requests) {
            if (request == null || request.getProductId() == null || !products.add(request.getProductId())
                    || request.getQty() == null || request.getQty() <= 0
                    || request.getRefDoc() == null || request.getRefDoc().isBlank()) {
                throw new IllegalArgumentException("Each receipt line needs a unique product, positive quantity and reference");
            }
        }
        // Stable order prevents opposite multi-product receipts from acquiring locks in a different order.
        return requests.stream().sorted(Comparator.comparing(ReceiveStagingRequest::getProductId))
                .map(this::receiveIntoStaging).toList();
    }

    @Transactional(readOnly = true)
    public List<StockOnHandDto> getStagingInventory() {
        Optional<LocationCode> stagingLocOpt = locationCodeRepository.findById(STAGING_LOCATION_ID)
                .or(() -> locationCodeRepository.findByCodeIgnoreCase(STAGING_LOCATION_CODE));
        if (stagingLocOpt.isEmpty()) {
            return Collections.emptyList();
        }
        List<StockOnHand> items = stockOnHandRepository.findByLocationId(stagingLocOpt.get().getId());
        return items.stream()
                .filter(s -> s.getQty() != null && s.getQty() > 0)
                .map(StockOnHandDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Put-away suggestions: batch loads stock-room stock in ONE query to avoid N+1 queries.
     */
    @Transactional(readOnly = true)
    public PutAwaySuggestionDto getPutAwaySuggestions(String productId, String batchNo) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        LocationCode stagingLoc = locationCodeRepository.findById(STAGING_LOCATION_ID)
                .or(() -> locationCodeRepository.findByCodeIgnoreCase(STAGING_LOCATION_CODE))
                .orElseThrow(() -> new IllegalStateException("Staging location does not exist"));

        List<StockOnHand> stagingStocks = stockOnHandRepository.findByProductAndLocation(productId, stagingLoc.getId());
        
        int stagingQty = 0;
        String detectedBatch = batchNo;
        String detectedExpiry = null;

        for (StockOnHand s : stagingStocks) {
            if (batchNo == null || batchNo.equalsIgnoreCase(s.getBatchNo())) {
                stagingQty += (s.getQty() != null ? s.getQty() : 0);
                if (detectedBatch == null) detectedBatch = s.getBatchNo();
                if (detectedExpiry == null) detectedExpiry = s.getExpiryDate();
            }
        }

        PutAwaySuggestionDto dto = new PutAwaySuggestionDto();
        dto.setProductId(product.getId());
        dto.setProductName(product.getNameEn());
        dto.setSku(product.getSku());
        dto.setStagingLocationId(stagingLoc.getId());
        dto.setStagingQty(stagingQty);
        dto.setBatchNo(detectedBatch);
        dto.setExpiryDate(detectedExpiry);
        dto.setTemperatureClass(product.getTemperatureClass());

        // Find candidate stock-room locations
        List<LocationCode> stockRoomLocations = locationCodeRepository.findByAreaOrderByCodeAsc("WAREHOUSE");
        String prodTemp = product.getTemperatureClass() != null ? product.getTemperatureClass().toUpperCase() : "AMBIENT";

        // Query linked stock room if any
        String linkedStockCode = null; // Receiving must first be put away into a warehouse.

        // BATCH QUERY: fetch all stocks for all stockRoomLocations in ONE single query (no N+1!)
        List<String> stockRoomIds = stockRoomLocations.stream().map(LocationCode::getId).collect(Collectors.toList());
        List<StockOnHand> allStockRoomStocks = stockOnHandRepository.findByLocationIds(stockRoomIds);
        Map<String, List<StockOnHand>> stockByLocId = allStockRoomStocks.stream()
                .collect(Collectors.groupingBy(s -> s.getLocation().getId()));

        List<SuggestedSlotDto> suggestions = new ArrayList<>();

        for (LocationCode loc : stockRoomLocations) {
            if (loc.getId().equals(stagingLoc.getId()) || loc.getCode().equalsIgnoreCase(STAGING_LOCATION_CODE)) {
                continue;
            }
            if (loc.getStatus() != null && !"ACTIVE".equalsIgnoreCase(loc.getStatus())) {
                continue;
            }

            String locTemp = loc.getTemperatureClass() != null ? loc.getTemperatureClass().toUpperCase() : "AMBIENT";
            boolean tempMatch = prodTemp.equalsIgnoreCase(locTemp) || 
                               ("AMBIENT".equalsIgnoreCase(prodTemp) && "AMBIENT".equalsIgnoreCase(locTemp));
            if (!tempMatch) {
                continue;
            }

            List<StockOnHand> locStocks = stockByLocId.getOrDefault(loc.getId(), Collections.emptyList());
            int totalQtyAtLoc = locStocks.stream().mapToInt(s -> s.getQty() != null ? s.getQty() : 0).sum();
            boolean hasSameProduct = locStocks.stream().anyMatch(s -> s.getProduct().getId().equals(product.getId()) && s.getQty() > 0);
            boolean isLinked = linkedStockCode != null && linkedStockCode.equalsIgnoreCase(loc.getCode());

            int matchScore = 30;
            if (isLinked) matchScore += 70;
            else if (hasSameProduct) matchScore += 50;
            else if (totalQtyAtLoc == 0) matchScore += 20;

            SuggestedSlotDto slot = new SuggestedSlotDto();
            slot.setLocationId(loc.getId());
            slot.setCode(loc.getCode());
            slot.setCanonicalCode(loc.getCanonicalCode());
            slot.setStaffGuideName(loc.getStaffGuideName());
            slot.setAisle(loc.getAisle());
            slot.setBay(loc.getBay());
            slot.setShelf(loc.getShelf());
            slot.setTemperatureClass(locTemp);
            slot.setCurrentStockQty(totalQtyAtLoc);
            slot.setLinked(isLinked);
            slot.setMatchScore(matchScore);

            suggestions.add(slot);
        }

        suggestions.sort(Comparator.comparingInt(SuggestedSlotDto::getMatchScore).reversed()
                .thenComparingInt(SuggestedSlotDto::getCurrentStockQty));

        dto.setSuggestions(suggestions.stream().limit(8).collect(Collectors.toList()));
        return dto;
    }

    /**
     * Put away stock from staging into target stock room location.
     */
    @Transactional
    public StockMovementDto confirmPutAway(PutAwayStockRequest req) {
        LocationCode stagingLoc = getOrCreateStagingLocation();
        if (req.getFromLocationId() == null || req.getFromLocationId().trim().isEmpty()) {
            req.setFromLocationId(stagingLoc.getId());
        }
        StockMovement movement = stockMovementService.putAway(req);
        return StockMovementDto.fromEntity(movement);
    }

    @Transactional
    public LocationCode getOrCreateStagingLocation() {
        return locationCodeRepository.findById(STAGING_LOCATION_ID)
                .or(() -> locationCodeRepository.findByCodeIgnoreCase(STAGING_LOCATION_CODE))
                .or(() -> locationCodeRepository.findByCanonicalCodeIgnoreCase("BG01-SR-RCV-A-B01-A"))
                .orElseGet(() -> {
                    LocationCode loc = LocationCode.create();
                    loc.setId(STAGING_LOCATION_ID);
                    loc.setCode(STAGING_LOCATION_CODE);
                    loc.setCanonicalCode("BG01-SR-RCV-A-B01-A");
                    loc.setStaffGuideName("Stock Room • Receiving Staging Area");
                    loc.setArea("STOCK_ROOM");
                    loc.setZone("SR");
                    loc.setZoneName("Receiving Staging");
                    loc.setAisle("RCV");
                    loc.setBay("01");
                    loc.setShelf("A");
                    loc.setStatus("ACTIVE");
                    loc.setTemperatureClass("AMBIENT");
                    loc.setWalkingSequence(0);
                    return locationCodeRepository.save(loc);
                });
    }
}
