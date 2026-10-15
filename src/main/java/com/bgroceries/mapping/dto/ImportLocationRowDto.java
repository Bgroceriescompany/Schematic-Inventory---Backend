package com.bgroceries.mapping.dto;

import java.util.ArrayList;
import java.util.List;

public class ImportLocationRowDto {
    private int rowNumber;
    private String rawCode;
    private String zone;
    private String fixture;
    private String face;
    private String bay;
    private String level;
    private String position;
    private String area; // STORE or STOCK_ROOM
    private String category;
    private String canonicalCode;
    private String staffGuideName;
    private boolean valid = true;
    private List<String> errors = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();

    public ImportLocationRowDto() {}

    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

    public String getRawCode() { return rawCode; }
    public void setRawCode(String rawCode) { this.rawCode = rawCode; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getFixture() { return fixture; }
    public void setFixture(String fixture) { this.fixture = fixture; }

    public String getFace() { return face; }
    public void setFace(String face) { this.face = face; }

    public String getBay() { return bay; }
    public void setBay(String bay) { this.bay = bay; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCanonicalCode() { return canonicalCode; }
    public void setCanonicalCode(String canonicalCode) { this.canonicalCode = canonicalCode; }

    public String getStaffGuideName() { return staffGuideName; }
    public void setStaffGuideName(String staffGuideName) { this.staffGuideName = staffGuideName; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public void addError(String err) {
        this.errors.add(err);
        this.valid = false;
    }

    public void addWarning(String warn) {
        this.warnings.add(warn);
    }
}
