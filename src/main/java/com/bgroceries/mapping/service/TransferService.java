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
public class TransferService {

    @Autowired
    private TransferOrderRepository transferOrderRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private StockOnHandRepository stockOnHandRepository;

    @Autowired
    private LocationCodeRepository locationCodeRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<TransferOrder> getAllTransferOrders() {
        return transferOrderRepository.findAll();
    }

    public Optional<TransferOrder> getTransferOrderById(String id) {
        return transferOrderRepository.findById(id);
    }

    public List<TransferOrder> getTransferOrdersByStatus(String status) {
        return transferOrderRepository.findByStatus(status);
    }

    @Transactional
    public TransferOrder createTransferOrder(TransferOrder transferOrder) {
        if (transferOrder.getTransferNumber() == null || transferOrder.getTransferNumber().isEmpty()) {
            transferOrder.setTransferNumber(generateTransferNumber());
        }

        if (transferOrder.getFromLocation() != null) {
            transferOrder.setFromLocationCode(transferOrder.getFromLocation().getCode());
        }

        if (transferOrder.getToLocation() != null) {
            transferOrder.setToLocationCode(transferOrder.getToLocation().getCode());
        }

        return transferOrderRepository.save(transferOrder);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@stockDocumentAccess.canTransfer(#p0)")
    public TransferOrder shipTransfer(String id, String shippedBy) {
        TransferOrder transfer = transferOrderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transfer order not found: " + id));

        if (!"APPROVED".equals(transfer.getStatus())) {
            throw new RuntimeException("Can only ship approved transfers");
        }

        for (TransferLine line : transfer.getLines()) {
            if (line.getRequestedQty() > 0) {
                // Create stock movement OUT
                StockMovement movementOut = new StockMovement();
                movementOut.setProduct(line.getProduct());
                movementOut.setFromLocation(transfer.getFromLocation());
                movementOut.setQty(line.getRequestedQty());
                movementOut.setType("TRANSFER_OUT");
                movementOut.setDocumentType("TRANSFER");
                movementOut.setDocumentId(transfer.getId());
                movementOut.setDocumentNumber(transfer.getTransferNumber());
                movementOut.setLineId(line.getId());
                movementOut.setBatchNo(line.getBatchNo());
                movementOut.setReason("Transfer to " + transfer.getToLocationCode());
                movementOut = stockMovementRepository.save(movementOut);

                // Update stock on hand - decrease from location
                updateStockOnHand(line.getProduct().getId(), transfer.getFromLocation().getId(),
                    line.getBatchNo(), -line.getRequestedQty());

                line.setShippedQty(line.getRequestedQty());
                line.setStatus("SHIPPED");
                line.setMovementOut(movementOut);
            }
        }

        transfer.setStatus("IN_TRANSIT");
        transfer.setShippedBy(shippedBy);
        transfer.setShippingDate(LocalDateTime.now());

        return transferOrderRepository.save(transfer);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@stockDocumentAccess.canTransfer(#p0)")
    public TransferOrder receiveTransfer(String id, String receivedBy) {
        TransferOrder transfer = transferOrderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transfer order not found: " + id));

        if (!"IN_TRANSIT".equals(transfer.getStatus())) {
            throw new RuntimeException("Can only receive in-transit transfers");
        }

        for (TransferLine line : transfer.getLines()) {
            if (line.getReceivedQty() > 0) {
                // Create stock movement IN
                StockMovement movementIn = new StockMovement();
                movementIn.setProduct(line.getProduct());
                movementIn.setToLocation(transfer.getToLocation());
                movementIn.setQty(line.getReceivedQty());
                movementIn.setType("TRANSFER_IN");
                movementIn.setDocumentType("TRANSFER");
                movementIn.setDocumentId(transfer.getId());
                movementIn.setDocumentNumber(transfer.getTransferNumber());
                movementIn.setLineId(line.getId());
                movementIn.setBatchNo(line.getBatchNo());
                movementIn.setReason("Transfer from " + transfer.getFromLocationCode());
                movementIn = stockMovementRepository.save(movementIn);

                // Update stock on hand - increase at to_location
                updateStockOnHand(line.getProduct().getId(), transfer.getToLocation().getId(),
                    line.getBatchNo(), line.getReceivedQty());

                line.setVarianceQty(line.getReceivedQty() - line.getShippedQty());
                line.setStatus("RECEIVED");
                line.setMovementIn(movementIn);
            }
        }

        transfer.setStatus("COMPLETED");
        transfer.setReceivedBy(receivedBy);
        transfer.setActualArrival(LocalDateTime.now());
        transfer.setCompletedAt(LocalDateTime.now());

        return transferOrderRepository.save(transfer);
    }

    private void updateStockOnHand(String productId, String locationId, String batchNo, int qtyChange) {
        String sohId = "soh-" + productId + "-" + locationId +
            (batchNo != null ? "-" + batchNo : "");

        Optional<StockOnHand> sohOpt = stockOnHandRepository.findById(sohId);
        StockOnHand soh;

        if (qtyChange > 0) {
            if (sohOpt.isPresent()) {
                soh = sohOpt.get();
                soh.setQty(soh.getQty() + qtyChange);
            } else {
                soh = new StockOnHand();
                soh.setId(sohId);
                soh.setProduct(productRepository.findById(productId).orElseThrow());
                soh.setLocation(locationCodeRepository.findById(locationId).orElseThrow());
                soh.setBatchNo(batchNo);
                soh.setQty(qtyChange);
            }
        } else {
            soh = sohOpt.orElseThrow(() -> new RuntimeException("Stock not found at location"));
            int newQty = soh.getQty() + qtyChange;
            if (newQty < 0) {
                throw new RuntimeException("Insufficient stock for transfer");
            }
            soh.setQty(newQty);
        }

        stockOnHandRepository.save(soh);
    }

    private String generateTransferNumber() {
        long count = transferOrderRepository.count();
        return String.format("TRF-%06d", count + 1);
    }
}
