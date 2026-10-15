package com.bgroceries.mapping.dto;

import java.util.ArrayList;
import java.util.List;

public class DryRunImportResult {
    private int totalRows;
    private int validRowsCount;
    private int errorRowsCount;
    private int duplicateCount;
    private boolean canConfirm;
    private String summary;
    private List<ImportLocationRowDto> rows = new ArrayList<>();

    public DryRunImportResult() {}

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getValidRowsCount() { return validRowsCount; }
    public void setValidRowsCount(int validRowsCount) { this.validRowsCount = validRowsCount; }

    public int getErrorRowsCount() { return errorRowsCount; }
    public void setErrorRowsCount(int errorRowsCount) { this.errorRowsCount = errorRowsCount; }

    public int getDuplicateCount() { return duplicateCount; }
    public void setDuplicateCount(int duplicateCount) { this.duplicateCount = duplicateCount; }

    public boolean isCanConfirm() { return canConfirm; }
    public void setCanConfirm(boolean canConfirm) { this.canConfirm = canConfirm; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<ImportLocationRowDto> getRows() { return rows; }
    public void setRows(List<ImportLocationRowDto> rows) { this.rows = rows; }
}
