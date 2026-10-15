package com.bgroceries.mapping.dto;

import jakarta.validation.constraints.NotBlank;

public class ScanConfirmationRequest {
    @NotBlank(message = "Scanned barcode/QR code is required")
    private String scannedCode;

    public ScanConfirmationRequest() {}

    public String getScannedCode() { return scannedCode; }
    public void setScannedCode(String scannedCode) { this.scannedCode = scannedCode; }
}
