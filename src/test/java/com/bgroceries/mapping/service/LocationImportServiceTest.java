package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.DryRunImportResult;
import com.bgroceries.mapping.dto.ImportLocationRowDto;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Zone;
import com.bgroceries.mapping.repository.LocationAliasRepository;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationImportServiceTest {

    @Mock
    private LocationCodeRepository locationCodeRepository;
    @Mock
    private LocationAliasRepository aliasRepository;
    @Mock
    private ZoneRepository zoneRepository;

    private CanonicalCodeService canonicalCodeService;
    private LocationImportService service;

    @BeforeEach
    void setUp() {
        canonicalCodeService = new CanonicalCodeService();
        ReflectionTestUtils.setField(canonicalCodeService, "storePrefix", "BG01");
        ReflectionTestUtils.setField(canonicalCodeService, "patternTemplate", "BG01-{zone}-{fixture}-{face}-B{bay}-{level}{pos}");
        ReflectionTestUtils.setField(canonicalCodeService, "regexPattern", "^BG01-[A-Z]{2,4}-[A-Z0-9]+-[A-Z]-B\\d{2}-[A-Z](-P\\d{2})?$");

        service = new LocationImportService(locationCodeRepository, aliasRepository, zoneRepository, canonicalCodeService);

        Zone grcZone = new Zone("z-grc", "STORE", 1, "GRC", "Grocery", "គ្រឿងទេស", "AMBIENT");
        when(zoneRepository.findAll()).thenReturn(Collections.singletonList(grcZone));
    }

    @Test
    void testDryRunIgnoresUncodedMappingZones() {
        Zone coded = new Zone("z-grc", "STORE", 1, "GRC", "Grocery", "", "AMBIENT");
        Zone blank = new Zone();
        blank.setCode(" ");
        when(zoneRepository.findAll()).thenReturn(List.of(coded, new Zone(), blank));
        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("GRC");
        row.setFixture("G01");
        row.setFace("A");
        row.setBay("1");
        row.setLevel("A");
        assertTrue(service.dryRun(List.of(row)).isCanConfirm());
    }

    @Test
    void testDryRunDetectsFormulaErrors() {
        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("GRC");
        row.setFixture("#REF!");
        row.setBay("1");
        row.setLevel("A");

        DryRunImportResult res = service.dryRun(Collections.singletonList(row));

        assertFalse(res.isCanConfirm());
        assertEquals(1, res.getErrorRowsCount());
        assertTrue(row.getErrors().stream().anyMatch(e -> e.contains("#REF!")));
    }

    @Test
    void testDryRunRejectsUnknownZone() {
        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("XYZ");
        row.setFixture("G01");
        row.setBay("1");
        row.setLevel("A");

        DryRunImportResult res = service.dryRun(Collections.singletonList(row));

        assertFalse(res.isCanConfirm());
        assertTrue(row.getErrors().stream().anyMatch(e -> e.contains("Unknown zone")));
    }

    @Test
    void testDryRunRejectsIllegalCharactersInZone() {
        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("BAD_ZONE!");
        row.setFixture("G01");
        row.setBay("1");
        row.setLevel("A");

        DryRunImportResult res = service.dryRun(Collections.singletonList(row));

        assertFalse(res.isCanConfirm());
        assertTrue(row.getErrors().stream().anyMatch(e -> e.contains("Illegal characters in zone")));
    }

    @Test
    void testDryRunRejectsDuplicateInDbWithoutUpserting() {
        LocationCode existing = LocationCode.create();
        existing.setId("loc-ex");
        existing.setCode("BG01-GRC-G01-A-B01-A");
        existing.setCanonicalCode("BG01-GRC-G01-A-B01-A");

        when(locationCodeRepository.findAll()).thenReturn(Collections.singletonList(existing));

        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("GRC");
        row.setFixture("G01");
        row.setFace("A");
        row.setBay("1");
        row.setLevel("A");

        DryRunImportResult res = service.dryRun(Collections.singletonList(row));

        assertFalse(res.isCanConfirm());
        assertEquals(1, res.getDuplicateCount());
        assertTrue(row.getErrors().stream().anyMatch(e -> e.contains("Duplicate code rejected")));
    }

    @Test
    void testDryRunAcceptsValidRow() {
        when(locationCodeRepository.findAll()).thenReturn(Collections.emptyList());
        when(aliasRepository.findAll()).thenReturn(Collections.emptyList());

        ImportLocationRowDto row = new ImportLocationRowDto();
        row.setZone("GRC");
        row.setFixture("G01");
        row.setFace("A");
        row.setBay("1");
        row.setLevel("A");

        DryRunImportResult res = service.dryRun(Collections.singletonList(row));

        assertTrue(res.isCanConfirm());
        assertEquals(1, res.getValidRowsCount());
        assertEquals(0, res.getErrorRowsCount());
        assertEquals("BG01-GRC-G01-A-B01-A", row.getCanonicalCode());
        assertEquals("GRC • G01 Face A Bay 01 Shelf A", row.getStaffGuideName());
    }
}
