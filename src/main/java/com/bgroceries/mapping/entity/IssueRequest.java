package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "issue_requests")
public class IssueRequest {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "issue_number", length = 100, unique = true, nullable = false)
    private String issueNumber;

    @Column(name = "request_type", length = 50, nullable = false)
    private String requestType = "SALES_FLOOR";

    @Column(name = "requested_by", length = 100, nullable = false)
    private String requestedBy;

    @Column(length = 100)
    private String department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_location_id", nullable = false)
    private LocationCode fromLocation;

    @Column(name = "from_location_code", length = 100)
    private String fromLocationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_location_id")
    private LocationCode toLocation;

    @Column(name = "to_location_code", length = 100)
    private String toLocationCode;

    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;

    @Column(name = "required_date")
    private LocalDateTime requiredDate;

    @Column(length = 50, nullable = false)
    private String status = "DRAFT";

    @Column(length = 20)
    private String priority = "NORMAL";

    @Column(name = "total_lines")
    private Integer totalLines = 0;

    @Column(name = "picked_lines")
    private Integer pickedLines = 0;

    @Column(name = "issued_lines")
    private Integer issuedLines = 0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "picked_by", length = 100)
    private String pickedBy;

    @Column(name = "issued_by", length = 100)
    private String issuedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @OneToMany(mappedBy = "issueRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<IssueLine> lines = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        requestDate = LocalDateTime.now();
        if (id == null || id.isEmpty()) {
            id = "ISS-" + java.util.UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIssueNumber() { return issueNumber; }
    public void setIssueNumber(String issueNumber) { this.issueNumber = issueNumber; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public LocationCode getFromLocation() { return fromLocation; }
    public void setFromLocation(LocationCode fromLocation) { this.fromLocation = fromLocation; }

    public String getFromLocationCode() { return fromLocationCode; }
    public void setFromLocationCode(String fromLocationCode) { this.fromLocationCode = fromLocationCode; }

    public LocationCode getToLocation() { return toLocation; }
    public void setToLocation(LocationCode toLocation) { this.toLocation = toLocation; }

    public String getToLocationCode() { return toLocationCode; }
    public void setToLocationCode(String toLocationCode) { this.toLocationCode = toLocationCode; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public LocalDateTime getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDateTime requiredDate) { this.requiredDate = requiredDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getTotalLines() { return totalLines; }
    public void setTotalLines(Integer totalLines) { this.totalLines = totalLines; }

    public Integer getPickedLines() { return pickedLines; }
    public void setPickedLines(Integer pickedLines) { this.pickedLines = pickedLines; }

    public Integer getIssuedLines() { return issuedLines; }
    public void setIssuedLines(Integer issuedLines) { this.issuedLines = issuedLines; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getPickedBy() { return pickedBy; }
    public void setPickedBy(String pickedBy) { this.pickedBy = pickedBy; }

    public String getIssuedBy() { return issuedBy; }
    public void setIssuedBy(String issuedBy) { this.issuedBy = issuedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public List<IssueLine> getLines() { return lines; }
    public void setLines(List<IssueLine> lines) { this.lines = lines; }
}
