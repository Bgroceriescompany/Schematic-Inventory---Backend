package com.bgroceries.mapping.dto;

public class RenameRequest {
    private String nameEn;
    private String nameKm;

    public RenameRequest() {}
    public RenameRequest(String nameEn, String nameKm) {
        this.nameEn = nameEn;
        this.nameKm = nameKm;
    }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameKm() { return nameKm; }
    public void setNameKm(String nameKm) { this.nameKm = nameKm; }
}
