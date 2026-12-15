package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReceivingService {

    @Autowired
    private ReceivingDocumentRepository receivingDocumentRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private LocationCodeRepository locationCodeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private StockOnHandRepository stockOnHandRepository;

    public List<ReceivingDocument> getAllReceivingDocuments() {
        return receivingDocumentRepository.findAll();
    }

    public Optional<ReceivingDocument> getReceivingDocumentById(String id) {
        return receivingDocumentRepository.findById(id);
    }

    public Optional<ReceivingDocument> getReceivingDocumentByGrnNumber(String grnNumber) {
        return receivingDocumentRepository.findByGrnNumber(grnNumber);
    }

    public List<ReceivingDocument> getReceivingDocumentsByStatus(String status) {
        return receivingDocumentRepository.findByStatus(status);
    }

    @Transactional
    public ReceivingDocument createReceivingDocument(ReceivingDocument receivingDocument) {
        if (receivingDocument.getGrnNumber() == null || receivingDocument.getGrnNumber().isEmpty()) {
            receivingDocument.setGrnNumber(generateGrnNumber());
        }

        if (receivingDocument.getReceivingLocation() != null) {
            receivingDocument.setReceivingLocationCode(receivingDocument.getReceivingLocation().getCode());
        }

        return receivingDocumentRepository.save(receivingDocument);
    }

    @Transactional
    public ReceivingDocument updateReceivingDocument(String id, ReceivingDocument updatedDocument) {
        ReceivingDocument existing = receivingDocumentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Receiving document not found: " + id));

        existing.setSupplierName(updatedDocument.getSupplierName());
        existing.setNotes(updatedDocument.getNotes());
        existing.setDriverName(updatedDocument.getDriverName());
        existing.setVehicleNumber(updatedDocument.getVehicleNumber());
        existing.setDeliveryNoteRef(updatedDocument.getDeliveryNoteRef());

        return receivingDocumentRepository.save(existing);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@stockDocumentAccess.canReceive(#p0)")
    public ReceivingDocument postReceivingDocument(String id, String postedBy) {
        ReceivingDocument grn = receivingDocumentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Receiving document not found: " + id));

        if (!"VERIFIED".equals(grn.getStatus())) {
            throw new RuntimeException("Can only post verified receiving documents");
        }

        // Process each line and create stock movements
        for (ReceivingLine line : grn.getLines()) {
            if (line.getAcceptedQty() > 0) {
                // Create stock movement
                StockMovement movement = new StockMovement();
                movement.setProduct(line.getProduct());
                movement.setToLocation(line.getLocation());
                movement.setQty(line.getAcceptedQty());
                movement.setType("RECEIVE");
                movement.setDocumentType("GRN");
                movement.setDocumentId(grn.getId());
                movement.setDocumentNumber(grn.getGrnNumber());
                movement.setLineId(line.getId());
                movement.setBatchNo(line.getBatchNo());
                movement.setExpiryDate(line.getExpiryDate() != null ? line.getExpiryDate().toString() : null);
                movement.setUnitCost(line.getUnitCost());
                movement.setTotalCost(line.getLineTotal());
                movement.setReason("Goods received from " + grn.getSupplierName());
                movement = stockMovementRepository.save(movement);

                // Update stock on hand
                updateStockOnHand(line.getProduct().getId(), line.getLocation().getId(),
                    line.getBatchNo(), line.getAcceptedQty());

                line.setStockMovement(movement);
            }
        }

        grn.setStatus("POSTED");
        grn.setPostedBy(postedBy);
        grn.setPostedAt(LocalDateTime.now());

        return receivingDocumentRepository.save(grn);
    }

    private void updateStockOnHand(String productId, String locationId, String batchNo, int qty) {
        String sohId = "soh-" + productId + "-" + locationId +
            (batchNo != null ? "-" + batchNo : "");

        Optional<StockOnHand> sohOpt = stockOnHandRepository.findById(sohId);
        StockOnHand soh;

        if (sohOpt.isPresent()) {
            soh = sohOpt.get();
            soh.setQty(soh.getQty() + qty);
        } else {
            soh = new StockOnHand();
            soh.setId(sohId);
            soh.setProduct(productRepository.findById(productId).orElseThrow());
            soh.setLocation(locationCodeRepository.findById(locationId).orElseThrow());
            soh.setBatchNo(batchNo);
            soh.setQty(qty);
        }

        stockOnHandRepository.save(soh);
    }

    private String generateGrnNumber() {
        long count = receivingDocumentRepository.count();
        return String.format("GRN-%06d", count + 1);
    }
}
