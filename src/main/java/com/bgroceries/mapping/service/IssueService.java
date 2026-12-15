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
public class IssueService {

    @Autowired
    private IssueRequestRepository issueRequestRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private StockOnHandRepository stockOnHandRepository;

    @Autowired
    private LocationCodeRepository locationCodeRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<IssueRequest> getAllIssueRequests() {
        return issueRequestRepository.findAll();
    }

    public Optional<IssueRequest> getIssueRequestById(String id) {
        return issueRequestRepository.findById(id);
    }

    public List<IssueRequest> getIssueRequestsByStatus(String status) {
        return issueRequestRepository.findByStatus(status);
    }

    @Transactional
    public IssueRequest createIssueRequest(IssueRequest issueRequest) {
        if (issueRequest.getIssueNumber() == null || issueRequest.getIssueNumber().isEmpty()) {
            issueRequest.setIssueNumber(generateIssueNumber());
        }

        if (issueRequest.getFromLocation() != null) {
            issueRequest.setFromLocationCode(issueRequest.getFromLocation().getCode());
        }

        if (issueRequest.getToLocation() != null) {
            issueRequest.setToLocationCode(issueRequest.getToLocation().getCode());
        }

        return issueRequestRepository.save(issueRequest);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@stockDocumentAccess.canIssue(#p0)")
    public IssueRequest issueProducts(String id, String issuedBy) {
        IssueRequest issue = issueRequestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Issue request not found: " + id));

        if (!"APPROVED".equals(issue.getStatus()) && !"PICKING".equals(issue.getStatus())) {
            throw new RuntimeException("Can only issue approved requests");
        }

        for (IssueLine line : issue.getLines()) {
            if (line.getPickedQty() > 0) {
                // Create stock movement
                StockMovement movement = new StockMovement();
                movement.setProduct(line.getProduct());
                movement.setFromLocation(issue.getFromLocation());
                movement.setToLocation(issue.getToLocation());
                movement.setQty(line.getPickedQty());
                movement.setType("ISSUE");
                movement.setDocumentType("ISSUE");
                movement.setDocumentId(issue.getId());
                movement.setDocumentNumber(issue.getIssueNumber());
                movement.setLineId(line.getId());
                movement.setBatchNo(line.getBatchNo());
                movement.setReason("Issue to " + issue.getRequestType());
                movement = stockMovementRepository.save(movement);

                // Update stock on hand - decrease from location
                updateStockOnHand(line.getProduct().getId(), issue.getFromLocation().getId(),
                    line.getBatchNo(), -line.getPickedQty());

                // If there's a to_location, increase stock there
                if (issue.getToLocation() != null) {
                    updateStockOnHand(line.getProduct().getId(), issue.getToLocation().getId(),
                        line.getBatchNo(), line.getPickedQty());
                }

                line.setIssuedQty(line.getPickedQty());
                line.setStatus("ISSUED");
                line.setStockMovement(movement);
            }
        }

        issue.setStatus("COMPLETED");
        issue.setIssuedBy(issuedBy);
        issue.setIssuedAt(LocalDateTime.now());

        return issueRequestRepository.save(issue);
    }

    private void updateStockOnHand(String productId, String locationId, String batchNo, int qtyChange) {
        String sohId = "soh-" + productId + "-" + locationId +
            (batchNo != null ? "-" + batchNo : "");

        StockOnHand soh = stockOnHandRepository.findById(sohId)
            .orElseThrow(() -> new RuntimeException("Stock not found at location"));

        int newQty = soh.getQty() + qtyChange;
        if (newQty < 0) {
            throw new RuntimeException("Insufficient stock for issue");
        }

        soh.setQty(newQty);
        stockOnHandRepository.save(soh);
    }

    private String generateIssueNumber() {
        long count = issueRequestRepository.count();
        return String.format("ISS-%06d", count + 1);
    }
}
