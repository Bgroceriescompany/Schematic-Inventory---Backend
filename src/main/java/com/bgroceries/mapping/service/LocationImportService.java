package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.ConfirmImportRequest;
import com.bgroceries.mapping.dto.DryRunImportResult;
import com.bgroceries.mapping.dto.ImportLocationRowDto;
import com.bgroceries.mapping.entity.LocationAlias;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Zone;
import com.bgroceries.mapping.repository.LocationAliasRepository;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LocationImportService {

    private final LocationCodeRepository locationCodeRepository;
    private final LocationAliasRepository aliasRepository;
    private final ZoneRepository zoneRepository;
    private final CanonicalCodeService canonicalCodeService;

    private static final List<String> FORMULA_ERRORS = Arrays.asList("#REF!", "#VALUE!", "#N/A", "#NAME?", "#DIV/0!", "#NULL!", "#NUM!");

    public LocationImportService(LocationCodeRepository locationCodeRepository,
                                 LocationAliasRepository aliasRepository,
                                 ZoneRepository zoneRepository,
                                 CanonicalCodeService canonicalCodeService) {
        this.locationCodeRepository = locationCodeRepository;
        this.aliasRepository = aliasRepository;
        this.zoneRepository = zoneRepository;
        this.canonicalCodeService = canonicalCodeService;
    }

    @Transactional(readOnly = true)
    public DryRunImportResult dryRun(List<ImportLocationRowDto> rows) {
        DryRunImportResult result = new DryRunImportResult();
        if (rows == null || rows.isEmpty()) {
            result.setTotalRows(0);
            result.setSummary("No rows provided for import.");
            result.setCanConfirm(false);
            return result;
        }

        // Preload existing zones
        Map<String, Zone> zoneMap = zoneRepository.findAll().stream()
                .filter(z -> z.getCode() != null && !z.getCode().isBlank())
                .collect(Collectors.toMap(z -> z.getCode().trim().toUpperCase(Locale.ROOT), z -> z, (a, b) -> a));

        // Preload existing codes & aliases from DB
        Set<String> existingDbCodes = new HashSet<>();
        locationCodeRepository.findAll().forEach(l -> {
            if (l.getCode() != null) existingDbCodes.add(l.getCode().trim().toUpperCase());
            if (l.getCanonicalCode() != null) existingDbCodes.add(l.getCanonicalCode().trim().toUpperCase());
            if (l.getFullCode() != null) existingDbCodes.add(l.getFullCode().trim().toUpperCase());
            if (l.getBarcode() != null) existingDbCodes.add(l.getBarcode().trim().toUpperCase());
        });
        aliasRepository.findAll().forEach(a -> {
            if (a.getAliasCode() != null) existingDbCodes.add(a.getAliasCode().trim().toUpperCase());
        });

        Set<String> seenInFile = new HashSet<>();
        int validCount = 0;
        int errorCount = 0;
        int dupCount = 0;

        List<ImportLocationRowDto> evaluatedRows = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            ImportLocationRowDto row = rows.get(i);
            row.setRowNumber(i + 1);
            row.setValid(true);
            row.getErrors().clear();
            row.getWarnings().clear();

            // 1. Check for formula error strings
            checkFormulaErrors(row);

            // 2. Check for leading/trailing spaces
            checkWhitespace(row);

            // 3. Validate Zone
            String zoneStr = row.getZone();
            if (zoneStr == null || zoneStr.trim().isEmpty()) {
                row.addError("Zone is required.");
            } else {
                String cleanZone = zoneStr.trim().toUpperCase();
                // Check illegal characters
                if (cleanZone.contains(" ") || !cleanZone.matches("^[A-Z0-9&]{2,10}$")) {
                    row.addError("Illegal characters in zone: '" + zoneStr + "'. Zone must contain only uppercase alphanumeric characters.");
                } else {
                    String normZone = cleanZone.replace("&", "");
                    if (normZone.equals("DD")) normZone = "DND";
                    if (!zoneMap.containsKey(normZone) && !zoneMap.containsKey(cleanZone)) {
                        row.addError("Unknown zone: '" + zoneStr + "'. Zone does not exist in store configuration.");
                    }
                }
            }

            // 4. Validate Fixture / Bay / Shelf / Face
            String fixture = row.getFixture() != null ? row.getFixture().trim().toUpperCase() : "G01";
            String face = (row.getFace() != null && !row.getFace().trim().isEmpty()) ? row.getFace().trim().toUpperCase() : "A";
            if (!face.matches("^[A-Z]$")) {
                row.addError("Invalid face: '" + face + "'. Must be a single letter (e.g. A, B, C).");
            }

            int bayNum = 1;
            if (row.getBay() != null && !row.getBay().trim().isEmpty()) {
                try {
                    String digits = row.getBay().replaceAll("[^0-9]", "");
                    bayNum = Integer.parseInt(digits);
                    if (bayNum <= 0) {
                        row.addError("Bay number must be positive (got: " + row.getBay() + ").");
                    }
                } catch (Exception e) {
                    row.addError("Shelf/bay mismatch: invalid bay format '" + row.getBay() + "'.");
                }
            }

            String shelf = row.getLevel();
            if (shelf == null || shelf.trim().isEmpty()) {
                row.addError("Shelf/level letter is required.");
            } else {
                String lvl = canonicalCodeService.formatLevel(shelf);
                row.setLevel(lvl);
            }

            // 5. Construct Canonical Code
            if (row.isValid()) {
                try {
                    String cleanZ = canonicalCodeService.cleanZone(row.getZone());
                    Integer posVal = null;
                    if (row.getPosition() != null && !row.getPosition().trim().isEmpty()) {
                        String pDigits = row.getPosition().replaceAll("[^0-9]", "");
                        if (!pDigits.isEmpty()) posVal = Integer.parseInt(pDigits);
                    }
                    String canonical = canonicalCodeService.buildCanonicalCode(cleanZ, fixture, face, bayNum, row.getLevel(), posVal);
                    String staffGuide = canonicalCodeService.buildStaffGuideName(cleanZ, fixture, face, bayNum, row.getLevel(), posVal);
                    row.setCanonicalCode(canonical);
                    row.setStaffGuideName(staffGuide);

                    // 6. Check duplicate in file
                    if (seenInFile.contains(canonical)) {
                        row.addError("Duplicate code in import file: '" + canonical + "' appears more than once.");
                        dupCount++;
                    } else {
                        seenInFile.add(canonical);
                    }

                    // 7. Reject duplicate against database (CRITICAL RULE: Reject duplicates instead of upserting)
                    if (existingDbCodes.contains(canonical) || (row.getRawCode() != null && existingDbCodes.contains(row.getRawCode().trim().toUpperCase()))) {
                        row.addError("Duplicate code rejected: '" + canonical + "' already exists in database. System rejects duplicates instead of upserting.");
                        dupCount++;
                    }

                } catch (Exception e) {
                    row.addError("Failed to generate canonical code: " + e.getMessage());
                }
            }

            if (row.isValid()) {
                validCount++;
            } else {
                errorCount++;
            }
            evaluatedRows.add(row);
        }

        result.setTotalRows(rows.size());
        result.setValidRowsCount(validCount);
        result.setErrorRowsCount(errorCount);
        result.setDuplicateCount(dupCount);
        result.setRows(evaluatedRows);

        boolean canConfirm = (errorCount == 0 && dupCount == 0 && validCount > 0);
        result.setCanConfirm(canConfirm);

        if (canConfirm) {
            result.setSummary(String.format("All %d rows passed safe import validation. No duplicates detected. Ready for manager confirmation.", validCount));
        } else {
            result.setSummary(String.format("Import validation failed with %d error row(s) and %d duplicate(s). Duplicates and errors must be resolved before import.", errorCount, dupCount));
        }

        return result;
    }

    private void checkFormulaErrors(ImportLocationRowDto row) {
        for (String cellVal : Arrays.asList(row.getRawCode(), row.getZone(), row.getFixture(), row.getFace(), row.getBay(), row.getLevel(), row.getPosition())) {
            if (cellVal != null) {
                for (String errStr : FORMULA_ERRORS) {
                    if (cellVal.toUpperCase().contains(errStr)) {
                        row.addError("Formula error detected in cell: contains '" + errStr + "'.");
                        return;
                    }
                }
            }
        }
    }

    private void checkWhitespace(ImportLocationRowDto row) {
        if (row.getRawCode() != null && !row.getRawCode().equals(row.getRawCode().trim())) {
            row.addWarning("Leading/trailing whitespace detected in code.");
        }
        if (row.getZone() != null && !row.getZone().equals(row.getZone().trim())) {
            row.addWarning("Leading/trailing whitespace detected in zone.");
        }
        if (row.getFixture() != null && !row.getFixture().equals(row.getFixture().trim())) {
            row.addWarning("Leading/trailing whitespace detected in fixture.");
        }
    }

    @Transactional
    public Map<String, Object> confirmImport(ConfirmImportRequest req) {
        if (req == null || req.getRows() == null || req.getRows().isEmpty()) {
            throw new IllegalArgumentException("No valid rows provided for import.");
        }

        // Re-run strict dry-run to ensure absolutely no duplicates or invalid rows can be confirmed
        DryRunImportResult check = dryRun(req.getRows());
        if (!check.isCanConfirm()) {
            throw new IllegalArgumentException("Safe import rejected: " + check.getSummary());
        }

        List<LocationCode> savedList = new ArrayList<>();
        for (ImportLocationRowDto row : check.getRows()) {
            String locId = "loc-" + UUID.randomUUID().toString().substring(0, 8);
            String area = "STOCK_ROOM".equalsIgnoreCase(row.getArea()) ? "STOCK_ROOM" : "STORE";
            String locType = "STOCK_ROOM".equalsIgnoreCase(area) ? "STOCK_ROOM" : "MAIN_STORE";

            LocationCode loc = LocationCode.create();
            loc.setId(locId);
            loc.setCode(row.getCanonicalCode());
            loc.setFullCode(row.getCanonicalCode());
            loc.setCanonicalCode(row.getCanonicalCode());
            loc.setStore(canonicalCodeService.getStorePrefix());
            loc.setStoreName("B'Groceries Central");
            loc.setZone(canonicalCodeService.cleanZone(row.getZone()));
            loc.setZoneName(row.getZone());
            loc.setAisle(row.getFixture() != null ? row.getFixture().trim().toUpperCase() : "G01");
            loc.setBay("B" + canonicalCodeService.formatBay(row.getBay() != null ? Integer.parseInt(row.getBay().replaceAll("[^0-9]", "")) : 1));
            loc.setShelf(row.getLevel());
            loc.setFace(row.getFace() != null ? row.getFace().trim().toUpperCase() : "A");
            loc.setPosition(row.getPosition());
            loc.setBarcode(row.getCanonicalCode());
            loc.setStaffGuideName(row.getStaffGuideName());
            loc.setArea(area);
            loc.setLocationType(locType);
            loc.setStatus("ACTIVE");

            LocationCode savedLoc = locationCodeRepository.save(loc);

            // Save canonical alias
            aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, row.getCanonicalCode(), "CANONICAL"));
            aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, row.getStaffGuideName(), "STAFF_GUIDE"));
            if (row.getRawCode() != null && !row.getRawCode().trim().isEmpty() && !row.getRawCode().trim().equalsIgnoreCase(row.getCanonicalCode())) {
                aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, row.getRawCode().trim(), "WORKBOOK"));
            }

            savedList.add(savedLoc);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("importedCount", savedList.size());
        resp.put("confirmedBy", req.getConfirmedBy() != null ? req.getConfirmedBy() : "MANAGER");
        resp.put("status", "SUCCESS");
        return resp;
    }
}
