package com.bgroceries.mapping.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class CanonicalCodeService {

    @Value("${app.location.canonical.store-prefix:BG01}")
    private String storePrefix;

    @Value("${app.location.canonical.pattern:BG01-{zone}-{fixture}-{face}-B{bay}-{level}{pos}}")
    private String patternTemplate;

    @Value("${app.location.canonical.regex:^BG01-[A-Z]{2,4}-[A-Z0-9]+-[A-Z]-B\\d{2}-[A-Z](-P\\d{2})?$}")
    private String regexPattern;

    private static final Pattern CANONICAL_REGEX = Pattern.compile("^BG01-[A-Z]{2,4}-[A-Z0-9]+-[A-Z]-B\\d{2}-[A-Z](-P\\d{2})?$");

    public String getStorePrefix() { return storePrefix; }
    public String getPatternTemplate() { return patternTemplate; }
    public String getRegexPattern() { return regexPattern; }

    public String cleanZone(String rawZone) {
        if (rawZone == null || rawZone.trim().isEmpty()) {
            throw new IllegalArgumentException("Zone cannot be empty");
        }
        String clean = rawZone.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (clean.equals("DD") || clean.equals("DND")) return "DND";
        if (clean.equals("SRWAREHOUSE") || clean.equals("WAREHOUSE") || clean.equals("SR")) return "SR";
        if (clean.length() > 4) clean = clean.substring(0, 4);
        if (clean.length() < 2) {
            throw new IllegalArgumentException("Zone must be between 2 and 4 uppercase letters, got: " + rawZone);
        }
        return clean;
    }

    public String cleanFixture(String rawFixture) {
        if (rawFixture == null || rawFixture.trim().isEmpty()) {
            return "G01";
        }
        String clean = rawFixture.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        return clean.isEmpty() ? "G01" : clean;
    }

    public String cleanFace(String rawFace) {
        if (rawFace == null || rawFace.trim().isEmpty()) {
            return "A";
        }
        String clean = rawFace.replaceAll("[^A-Za-z]", "").toUpperCase();
        return clean.isEmpty() ? "A" : clean.substring(0, 1);
    }

    public String formatBay(int bay) {
        return String.format("%02d", Math.max(1, bay));
    }

    public String formatLevel(String rawLevel) {
        if (rawLevel == null || rawLevel.trim().isEmpty()) {
            return "A";
        }
        String trimmed = rawLevel.trim().toUpperCase();
        // If it's already a single letter
        if (trimmed.matches("^[A-Z]$")) {
            return trimmed;
        }
        // If it's numeric or like S01, S1, S2
        String digits = trimmed.replaceAll("[^0-9]", "");
        if (!digits.isEmpty()) {
            int num = Integer.parseInt(digits);
            if (num >= 1 && num <= 26) {
                return String.valueOf((char) ('A' + num - 1));
            }
        }
        return "A";
    }

    public String formatPosition(Integer pos) {
        if (pos == null || pos <= 0) {
            return "";
        }
        return "-P" + String.format("%02d", pos);
    }

    public String buildCanonicalCode(String zone, String fixture, String face, int bay, String level, Integer pos) {
        String z = cleanZone(zone);
        String fix = cleanFixture(fixture);
        String fc = cleanFace(face);
        String b = formatBay(bay);
        String lvl = formatLevel(level);
        String p = formatPosition(pos);

        return String.format("%s-%s-%s-%s-B%s-%s%s", storePrefix, z, fix, fc, b, lvl, p);
    }

    public String buildStaffGuideName(String zone, String fixture, String face, int bay, String level, Integer pos) {
        String z = cleanZone(zone);
        String fix = cleanFixture(fixture);
        String fc = cleanFace(face);
        String b = formatBay(bay);
        String lvl = formatLevel(level);
        String pStr = (pos != null && pos > 0) ? (" Pos " + String.format("%02d", pos)) : "";

        return String.format("%s • %s Face %s Bay %s Shelf %s%s", z, fix, fc, b, lvl, pStr);
    }

    public String buildWorkbookAlias(String zone, String fixture, String face, int bay, String level) {
        String z = cleanZone(zone);
        String fix = cleanFixture(fixture);
        String fc = cleanFace(face);
        String b = formatBay(bay);
        String lvl = formatLevel(level);

        return String.format("%s-%s-%s-B%s-%s", z, fix, fc, b, lvl);
    }

    public boolean validateCanonicalCode(String code) {
        if (code == null) return false;
        return Pattern.compile(regexPattern).matcher(code.trim()).matches();
    }
}
