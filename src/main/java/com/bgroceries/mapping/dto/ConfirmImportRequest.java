package com.bgroceries.mapping.dto;

import java.util.List;

public class ConfirmImportRequest {
    private List<ImportLocationRowDto> rows;
    private String confirmedBy;

    public ConfirmImportRequest() {}

    public List<ImportLocationRowDto> getRows() { return rows; }
    public void setRows(List<ImportLocationRowDto> rows) { this.rows = rows; }

    public String getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(String confirmedBy) { this.confirmedBy = confirmedBy; }
}
