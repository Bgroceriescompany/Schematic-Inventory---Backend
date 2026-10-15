package com.bgroceries.mapping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "count_session", indexes = {
    @Index(name = "idx_count_session_status", columnList = "status"),
    @Index(name = "idx_count_session_zone", columnList = "zone_code"),
    @Index(name = "idx_count_session_created", columnList = "created_at")
})
public class CountSession {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "session_no", nullable = false, unique = true, length = 100)
    private String sessionNo;

    @Column(name = "zone_id", length = 64)
    private String zoneId;

    @Column(name = "zone_code", length = 50)
    private String zoneCode;

    @Column(name = "status", nullable = false, length = 50)
    private String status = "DRAFT"; // DRAFT, COUNTING, REVIEW, APPROVED, CANCELLED

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "total_lines")
    private Integer totalLines = 0;

    @Column(name = "counted_lines")
    private Integer countedLines = 0;

    @Column(name = "discrepancy_lines")
    private Integer discrepancyLines = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    public CountSession() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionNo() { return sessionNo; }
    public void setSessionNo(String sessionNo) { this.sessionNo = sessionNo; }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Integer getTotalLines() { return totalLines != null ? totalLines : 0; }
    public void setTotalLines(Integer totalLines) { this.totalLines = totalLines; }

    public Integer getCountedLines() { return countedLines != null ? countedLines : 0; }
    public void setCountedLines(Integer countedLines) { this.countedLines = countedLines; }

    public Integer getDiscrepancyLines() { return discrepancyLines != null ? discrepancyLines : 0; }
    public void setDiscrepancyLines(Integer discrepancyLines) { this.discrepancyLines = discrepancyLines; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
}
