package com.bgroceries.mapping.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalCodeServiceTest {

    private CanonicalCodeService service;

    @BeforeEach
    void setUp() {
        service = new CanonicalCodeService();
        ReflectionTestUtils.setField(service, "storePrefix", "BG01");
        ReflectionTestUtils.setField(service, "patternTemplate", "BG01-{zone}-{fixture}-{face}-B{bay}-{level}{pos}");
        ReflectionTestUtils.setField(service, "regexPattern", "^BG01-[A-Z]{2,4}-[A-Z0-9]+-[A-Z]-B\\d{2}-[A-Z](-P\\d{2})?$");
    }

    @Test
    void testBuildCanonicalCodeWithoutPosition() {
        String code = service.buildCanonicalCode("GRC", "G01", "A", 2, "C", null);
        assertEquals("BG01-GRC-G01-A-B02-C", code);
        assertTrue(service.validateCanonicalCode(code));
    }

    @Test
    void testBuildCanonicalCodeWithPosition() {
        String code = service.buildCanonicalCode("BEV", "CH01", "B", 5, "B", 3);
        assertEquals("BG01-BEV-CH01-B-B05-B-P03", code);
        assertTrue(service.validateCanonicalCode(code));
    }

    @Test
    void testCleanZoneHandlesSpecialCases() {
        assertEquals("DND", service.cleanZone("D&D"));
        assertEquals("DND", service.cleanZone("DD"));
        assertEquals("SR", service.cleanZone("SR-WAREHOUSE"));
        assertEquals("PRO", service.cleanZone("PRO"));
        assertEquals("HBC", service.cleanZone("hbc"));
        assertThrows(IllegalArgumentException.class, () -> service.cleanZone("A"));
    }

    @Test
    void testFormatLevelStartsFromBottomAUpward() {
        assertEquals("A", service.formatLevel("1"));
        assertEquals("B", service.formatLevel("2"));
        assertEquals("C", service.formatLevel("S03"));
        assertEquals("D", service.formatLevel("s4"));
        assertEquals("E", service.formatLevel("E"));
    }

    @Test
    void testBuildStaffGuideName() {
        String guide = service.buildStaffGuideName("GRC", "G01", "A", 2, "C", null);
        assertEquals("GRC • G01 Face A Bay 02 Shelf C", guide);

        String guideWithPos = service.buildStaffGuideName("BEV", "CH01", "B", 5, "B", 3);
        assertEquals("BEV • CH01 Face B Bay 05 Shelf B Pos 03", guideWithPos);
    }
}
