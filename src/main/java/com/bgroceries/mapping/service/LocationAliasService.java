package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.FixtureDto;
import com.bgroceries.mapping.dto.LocationAliasDto;
import com.bgroceries.mapping.dto.ResolvedLocationDto;
import com.bgroceries.mapping.dto.StockOnHandDto;
import com.bgroceries.mapping.entity.Fixture;
import com.bgroceries.mapping.entity.LocationAlias;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.repository.FixtureRepository;
import com.bgroceries.mapping.repository.LocationAliasRepository;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LocationAliasService {

    private final LocationAliasRepository aliasRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final FixtureRepository fixtureRepository;
    private final StockOnHandRepository stockOnHandRepository;

    public LocationAliasService(LocationAliasRepository aliasRepository,
                                LocationCodeRepository locationCodeRepository,
                                FixtureRepository fixtureRepository,
                                StockOnHandRepository stockOnHandRepository) {
        this.aliasRepository = aliasRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.fixtureRepository = fixtureRepository;
        this.stockOnHandRepository = stockOnHandRepository;
    }

    @Transactional(readOnly = true)
    public ResolvedLocationDto resolveCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Location code cannot be empty");
        }
        String trimmed = code.trim();
        LocationCode location = null;
        String matchedScheme = "UNKNOWN";
        String matchedCode = trimmed;

        // 1. Try finding in location_alias
        Optional<LocationAlias> aliasOpt = aliasRepository.findByAliasCodeIgnoreCase(trimmed);
        if (aliasOpt.isPresent()) {
            LocationAlias alias = aliasOpt.get();
            location = locationCodeRepository.findById(alias.getLocationId()).orElse(null);
            matchedScheme = alias.getScheme();
            matchedCode = alias.getAliasCode();
        }

        // 2. If not found in alias, search location_codes directly
        if (location == null) {
            Optional<LocationCode> locOpt = locationCodeRepository.findByCanonicalCodeIgnoreCase(trimmed);
            if (locOpt.isPresent()) {
                location = locOpt.get();
                matchedScheme = "CANONICAL";
            } else {
                locOpt = locationCodeRepository.findByCodeIgnoreCase(trimmed);
                if (locOpt.isPresent()) {
                    location = locOpt.get();
                    matchedScheme = "OLD_APP";
                } else {
                    locOpt = locationCodeRepository.findByFullCode(trimmed);
                    if (locOpt.isPresent()) {
                        location = locOpt.get();
                        matchedScheme = "WORKBOOK";
                    } else {
                        List<LocationCode> byBc = locationCodeRepository.findByBarcode(trimmed);
                        if (!byBc.isEmpty()) {
                            location = byBc.get(0);
                            matchedScheme = "BARCODE";
                        }
                    }
                }
            }
        }

        if (location == null) {
            throw new IllegalArgumentException("Unknown location or alias code: '" + trimmed + "'");
        }

        ResolvedLocationDto result = new ResolvedLocationDto();
        result.setLocation(location);
        result.setCanonicalCode(location.getCanonicalCode() != null ? location.getCanonicalCode() : location.getCode());
        result.setStaffGuideName(location.getStaffGuideName());
        result.setMatchedCode(matchedCode);
        result.setMatchedScheme(matchedScheme);

        // Fetch aliases
        List<LocationAlias> aliases = aliasRepository.findByLocationId(location.getId());
        result.setAliases(aliases.stream().map(LocationAliasDto::fromEntity).collect(Collectors.toList()));

        // Fetch fixture if available
        if (location.getFixtureId() != null) {
            fixtureRepository.findById(location.getFixtureId())
                    .ifPresent(f -> result.setFixture(FixtureDto.fromEntity(f)));
        }

        // Fetch stock on hand
        List<StockOnHandDto> stocks = stockOnHandRepository.findByLocationId(location.getId())
                .stream().map(StockOnHandDto::fromEntity).collect(Collectors.toList());
        result.setStockOnHand(stocks);

        return result;
    }

    @Transactional
    public LocationAliasDto registerAlias(String locationId, String aliasCode, String scheme) {
        if (aliasCode == null || aliasCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Alias code cannot be empty");
        }
        String cleanAlias = aliasCode.trim();
        if (aliasRepository.existsByAliasCodeIgnoreCase(cleanAlias)) {
            throw new IllegalArgumentException("Alias code already exists: " + cleanAlias);
        }
        if (!locationCodeRepository.existsById(locationId)) {
            throw new IllegalArgumentException("Location not found with id: " + locationId);
        }

        LocationAlias alias = new LocationAlias(
                "alias-" + UUID.randomUUID().toString().substring(0, 8),
                locationId,
                cleanAlias,
                scheme != null ? scheme.toUpperCase() : "CUSTOM"
        );
        return LocationAliasDto.fromEntity(aliasRepository.save(alias));
    }

    @Transactional(readOnly = true)
    public List<LocationAliasDto> getAliasesForLocation(String locationId) {
        return aliasRepository.findByLocationId(locationId)
                .stream().map(LocationAliasDto::fromEntity).collect(Collectors.toList());
    }
}
