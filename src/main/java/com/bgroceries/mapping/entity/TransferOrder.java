package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transfer_orders")
public class TransferOrder {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "transfer_number", length = 100, unique = true, nullable = false)
    private String transferNumber;

    @Column(name = "transfer_type", length = 50, nullable = false)
    private String transferType = "LOCATION";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_location_id", nullable = false)
    private LocationCode fromLocation;

    @Column(name = "from_location_code", length = 100)
    private String fromLocationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_location_id", nullable = false)
    private LocationCode toLocation;

    @Column(name = "to_location_code", length = 100)
    private String toLocationCode;

    @Column(name = "transfer_date", nullable = false)
    private LocalDateTime transferDate;

    @Column(length = 50, nullable = false)
    private String status = "DRAFT";

    @Column(name = "requested_by", length = 100, nullable = false)
    private String requestedBy;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "shipped_by", length = 100)
    private String shippedBy;

    @Column(name = "received_by", length = 100)
    private String receivedBy;

    @Column(name = "total_lines")
    private Integer totalLines = 0;

    @Column(name = "shipped_lines")
    private Integer shippedLines = 0;

    @Column(name = "received_lines")
    private Integer receivedLines = 0;

    @Column(name = "discrepancy_lines")
    private Integer discrepancyLines = 0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "vehicle_number", length = 100)
    private String vehicleNumber;

    @Column(name = "driver_name")
    private String driverName;

    @Column(name = "shipping_date")
    private LocalDateTime shippingDate;

    @Column(name = "expected_arrival")
    private LocalDateTime expectedArrival;

    @Column(name = "actual_arrival")
    private LocalDateTime actualArrival;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "transferOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransferLine> lines = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        transferDate = LocalDateTime.now();
        if (id == null || id.isEmpty()) {
            id = "TRF-" + java.util.UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTransferNumber() { return transferNumber; }
    public void setTransferNumber(String transferNumber) { this.transferNumber = transferNumber; }

    public String getTransferType() { return transferType; }
    public void setTransferType(String transferType) { this.transferType = transferType; }

    public LocationCode getFromLocation() { return fromLocation; }
    public void setFromLocation(LocationCode fromLocation) { this.fromLocation = fromLocation; }

    public String getFromLocationCode() { return fromLocationCode; }
    public void setFromLocationCode(String fromLocationCode) { this.fromLocationCode = fromLocationCode; }

    public LocationCode getToLocation() { return toLocation; }
    public void setToLocation(LocationCode toLocation) { this.toLocation = toLocation; }

    public String getToLocationCode() { return toLocationCode; }
    public void setToLocationCode(String toLocationCode) { this.toLocationCode = toLocationCode; }

    public LocalDateTime getTransferDate() { return transferDate; }
    public void setTransferDate(LocalDateTime transferDate) { this.transferDate = transferDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getShippedBy() { return shippedBy; }
    public void setShippedBy(String shippedBy) { this.shippedBy = shippedBy; }

    public String getReceivedBy() { return receivedBy; }
    public void setReceivedBy(String receivedBy) { this.receivedBy = receivedBy; }

    public Integer getTotalLines() { return totalLines; }
    public void setTotalLines(Integer totalLines) { this.totalLines = totalLines; }

    public Integer getShippedLines() { return shippedLines; }
    public void setShippedLines(Integer shippedLines) { this.shippedLines = shippedLines; }

    public Integer getReceivedLines() { return receivedLines; }
    public void setReceivedLines(Integer receivedLines) { this.receivedLines = receivedLines; }

    public Integer getDiscrepancyLines() { return discrepancyLines; }
    public void setDiscrepancyLines(Integer discrepancyLines) { this.discrepancyLines = discrepancyLines; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public LocalDateTime getShippingDate() { return shippingDate; }
    public void setShippingDate(LocalDateTime shippingDate) { this.shippingDate = shippingDate; }

    public LocalDateTime getExpectedArrival() { return expectedArrival; }
    public void setExpectedArrival(LocalDateTime expectedArrival) { this.expectedArrival = expectedArrival; }

    public LocalDateTime getActualArrival() { return actualArrival; }
    public void setActualArrival(LocalDateTime actualArrival) { this.actualArrival = actualArrival; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public List<TransferLine> getLines() { return lines; }
    public void setLines(List<TransferLine> lines) { this.lines = lines; }
}
