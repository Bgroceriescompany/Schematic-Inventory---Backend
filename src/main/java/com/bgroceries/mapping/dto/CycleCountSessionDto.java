package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.CountSession;
import java.time.LocalDateTime;
import java.util.List;

public class CycleCountSessionDto {
    private String id;
    private String sessionNo;
    private String zoneId;
    private String zoneCode;
    private String status;
    private String createdBy;
    private String approvedBy;
    private String notes;
    private int totalLines;
    private int countedLines;
    private int discrepancyLines;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime approvedAt;
    private List<CycleCountLineDto> lines;

    public CycleCountSessionDto() {}

    public static CycleCountSessionDto fromEntity(CountSession s) {
        if (s == null) return null;
        CycleCountSessionDto dto = new CycleCountSessionDto();
        dto.setId(s.getId());
        dto.setSessionNo(s.getSessionNo());
        dto.setZoneId(s.getZoneId());
        dto.setZoneCode(s.getZoneCode());
        dto.setStatus(s.getStatus());
        dto.setCreatedBy(s.getCreatedBy());
        dto.setApprovedBy(s.getApprovedBy());
        dto.setNotes(s.getNotes());
        dto.setTotalLines(s.getTotalLines());
        dto.setCountedLines(s.getCountedLines());
        dto.setDiscrepancyLines(s.getDiscrepancyLines());
        dto.setCreatedAt(s.getCreatedAt());
        dto.setUpdatedAt(s.getUpdatedAt());
        dto.setApprovedAt(s.getApprovedAt());
        return dto;
    }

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

    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int totalLines) { this.totalLines = totalLines; }

    public int getCountedLines() { return countedLines; }
    public void setCountedLines(int countedLines) { this.countedLines = countedLines; }

    public int getDiscrepancyLines() { return discrepancyLines; }
    public void setDiscrepancyLines(int discrepancyLines) { this.discrepancyLines = discrepancyLines; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public List<CycleCountLineDto> getLines() { return lines; }
    public void setLines(List<CycleCountLineDto> lines) { this.lines = lines; }
}
