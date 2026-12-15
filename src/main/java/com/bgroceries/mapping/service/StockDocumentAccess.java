package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Component;

/** Apply the same boundaries to older document posting endpoints. */
@Component("stockDocumentAccess")
public class StockDocumentAccess {
    private final StockLocationAccess access;
    private final IssueRequestRepository issues;
    private final TransferOrderRepository transfers;
    private final ReceivingDocumentRepository receipts;
    private final CountLineRepository counts;
    public StockDocumentAccess(StockLocationAccess access, IssueRequestRepository issues,
            TransferOrderRepository transfers, ReceivingDocumentRepository receipts, CountLineRepository counts) {
        this.access = access; this.issues = issues; this.transfers = transfers; this.receipts = receipts; this.counts = counts;
    }
    private boolean allowed(LocationCode location) { return location != null && access.canManage(location.getId()); }
    public boolean canIssue(String id) {
        return issues.findById(id).map(d -> allowed(d.getFromLocation()) &&
                (d.getToLocation() == null || allowed(d.getToLocation()))).orElse(false);
    }
    public boolean canTransfer(String id) {
        return transfers.findById(id).map(d -> d.getFromLocation() != null && d.getToLocation() != null
                && access.canTransfer(d.getFromLocation().getId(), d.getToLocation().getId())).orElse(false);
    }
    public boolean canReceive(String id) {
        return receipts.findById(id).map(d -> d.getLines() != null && !d.getLines().isEmpty() &&
                d.getLines().stream().allMatch(l -> allowed(l.getLocation()))).orElse(false);
    }
    public boolean canApproveCount(String id) {
        var lines = counts.findBySessionId(id);
        return !lines.isEmpty() && lines.stream().allMatch(l -> allowed(l.getLocation()));
    }
}
