package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "receiving_documents")
public class ReceivingDocument {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "grn_number", length = 100, unique = true, nullable = false)
    private String grnNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_id")
    private PurchaseOrder purchaseOrder;

    @Column(name = "po_number", length = 100)
    private String poNumber;

    @Column(name = "supplier_name", nullable = false)
    private String supplierName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiving_location_id", nullable = false)
    private LocationCode receivingLocation;

    @Column(name = "receiving_location_code", length = 100)
    private String receivingLocationCode;

    @Column(name = "received_date", nullable = false)
    private LocalDateTime receivedDate;

    @Column(name = "received_by", length = 100, nullable = false)
    private String receivedBy;

    @Column(length = 50, nullable = false)
    private String status = "DRAFT";

    @Column(name = "total_lines")
    private Integer totalLines = 0;

    @Column(name = "verified_lines")
    private Integer verifiedLines = 0;

    @Column(name = "discrepancy_lines")
    private Integer discrepancyLines = 0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "driver_name")
    private String driverName;

    @Column(name = "vehicle_number", length = 100)
    private String vehicleNumber;

    @Column(name = "delivery_note_ref", length = 100)
    private String deliveryNoteRef;

    @Column(name = "photos_json", columnDefinition = "TEXT")
    private String photosJson;

    @Column(name = "verified_by", length = 100)
    private String verifiedBy;

    @Column(name = "posted_by", length = 100)
    private String postedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @Column(name = "audit_json", columnDefinition = "TEXT")
    private String auditJson;

    @OneToMany(mappedBy = "receivingDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReceivingLine> lines = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        receivedDate = LocalDateTime.now();
        if (id == null || id.isEmpty()) {
            id = "GRN-" + java.util.UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getGrnNumber() { return grnNumber; }
    public void setGrnNumber(String grnNumber) { this.grnNumber = grnNumber; }

    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }

    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String poNumber) { this.poNumber = poNumber; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public LocationCode getReceivingLocation() { return receivingLocation; }
    public void setReceivingLocation(LocationCode receivingLocation) { this.receivingLocation = receivingLocation; }

    public String getReceivingLocationCode() { return receivingLocationCode; }
    public void setReceivingLocationCode(String receivingLocationCode) { this.receivingLocationCode = receivingLocationCode; }

    public LocalDateTime getReceivedDate() { return receivedDate; }
    public void setReceivedDate(LocalDateTime receivedDate) { this.receivedDate = receivedDate; }

    public String getReceivedBy() { return receivedBy; }
    public void setReceivedBy(String receivedBy) { this.receivedBy = receivedBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getTotalLines() { return totalLines; }
    public void setTotalLines(Integer totalLines) { this.totalLines = totalLines; }

    public Integer getVerifiedLines() { return verifiedLines; }
    public void setVerifiedLines(Integer verifiedLines) { this.verifiedLines = verifiedLines; }

    public Integer getDiscrepancyLines() { return discrepancyLines; }
    public void setDiscrepancyLines(Integer discrepancyLines) { this.discrepancyLines = discrepancyLines; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getDeliveryNoteRef() { return deliveryNoteRef; }
    public void setDeliveryNoteRef(String deliveryNoteRef) { this.deliveryNoteRef = deliveryNoteRef; }

    public String getPhotosJson() { return photosJson; }
    public void setPhotosJson(String photosJson) { this.photosJson = photosJson; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }

    public LocalDateTime getPostedAt() { return postedAt; }
    public void setPostedAt(LocalDateTime postedAt) { this.postedAt = postedAt; }

    public String getAuditJson() { return auditJson; }
    public void setAuditJson(String auditJson) { this.auditJson = auditJson; }

    public List<ReceivingLine> getLines() { return lines; }
    public void setLines(List<ReceivingLine> lines) { this.lines = lines; }
}
