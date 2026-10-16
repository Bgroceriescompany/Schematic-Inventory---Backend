package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.ResolvedLocationDto;
import com.bgroceries.mapping.entity.LocationAlias;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.repository.FixtureRepository;
import com.bgroceries.mapping.repository.LocationAliasRepository;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationAliasServiceTest {

    @Mock
    private LocationAliasRepository aliasRepository;
    @Mock
    private LocationCodeRepository locationCodeRepository;
    @Mock
    private FixtureRepository fixtureRepository;
    @Mock
    private StockOnHandRepository stockOnHandRepository;

    private LocationAliasService service;

    @BeforeEach
    void setUp() {
        service = new LocationAliasService(aliasRepository, locationCodeRepository, fixtureRepository, stockOnHandRepository);
    }

    @Test
    void testResolveByAlias() {
        LocationAlias alias = new LocationAlias("a-1", "loc-1", "R1-G1-S1", "OLD_APP");
        LocationCode loc = LocationCode.create();
        loc.setId("loc-1");
        loc.setCode("BG01-SR-R01-A-B01-A");
        loc.setCanonicalCode("BG01-SR-R01-A-B01-A");

        when(aliasRepository.findByAliasCodeIgnoreCase("R1-G1-S1")).thenReturn(Optional.of(alias));
        when(locationCodeRepository.findById("loc-1")).thenReturn(Optional.of(loc));
        when(aliasRepository.findByLocationId("loc-1")).thenReturn(Collections.singletonList(alias));
        when(stockOnHandRepository.findByLocationId("loc-1")).thenReturn(Collections.emptyList());

        ResolvedLocationDto resolved = service.resolveCode("R1-G1-S1");

        assertNotNull(resolved);
        assertEquals("BG01-SR-R01-A-B01-A", resolved.getCanonicalCode());
        assertEquals("OLD_APP", resolved.getMatchedScheme());
        assertEquals("R1-G1-S1", resolved.getMatchedCode());
    }

    @Test
    void testResolveUnknownThrows() {
        when(aliasRepository.findByAliasCodeIgnoreCase("UNKNOWN-CODE")).thenReturn(Optional.empty());
        when(locationCodeRepository.findByCanonicalCodeIgnoreCase("UNKNOWN-CODE")).thenReturn(Optional.empty());
        when(locationCodeRepository.findByCodeIgnoreCase("UNKNOWN-CODE")).thenReturn(Optional.empty());
        when(locationCodeRepository.findByFullCode("UNKNOWN-CODE")).thenReturn(Optional.empty());
        when(locationCodeRepository.findByBarcode("UNKNOWN-CODE")).thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> service.resolveCode("UNKNOWN-CODE"));
    }
}
