package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.FixtureDto;
import com.bgroceries.mapping.dto.GenerateLocationsRequest;
import com.bgroceries.mapping.entity.Fixture;
import com.bgroceries.mapping.entity.LocationAlias;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Zone;
import com.bgroceries.mapping.repository.FixtureRepository;
import com.bgroceries.mapping.repository.LocationAliasRepository;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FixtureService {

    private final FixtureRepository fixtureRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final LocationAliasRepository aliasRepository;
    private final ZoneRepository zoneRepository;
    private final CanonicalCodeService canonicalCodeService;

    public FixtureService(FixtureRepository fixtureRepository,
                          LocationCodeRepository locationCodeRepository,
                          LocationAliasRepository aliasRepository,
                          ZoneRepository zoneRepository,
                          CanonicalCodeService canonicalCodeService) {
        this.fixtureRepository = fixtureRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.aliasRepository = aliasRepository;
        this.zoneRepository = zoneRepository;
        this.canonicalCodeService = canonicalCodeService;
    }

    @Transactional(readOnly = true)
    public List<FixtureDto> getAllFixtures() {
        List<Fixture> list = fixtureRepository.findAll();
        Map<String, Zone> zoneMap = zoneRepository.findAll().stream()
                .collect(Collectors.toMap(Zone::getId, z -> z, (a, b) -> a));

        return list.stream().map(f -> {
            FixtureDto dto = FixtureDto.fromEntity(f);
            if (f.getZoneId() != null && zoneMap.containsKey(f.getZoneId())) {
                Zone z = zoneMap.get(f.getZoneId());
                dto.setZoneCode(z.getCode());
                dto.setZoneName(z.getNameEn());
            }
            int locCount = locationCodeRepository.findByFixtureId(f.getId()).size();
            dto.setGeneratedLocationCount(locCount);
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FixtureDto getFixtureById(String id) {
        Fixture f = fixtureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fixture not found with id: " + id));
        FixtureDto dto = FixtureDto.fromEntity(f);
        if (f.getZoneId() != null) {
            zoneRepository.findById(f.getZoneId()).ifPresent(z -> {
                dto.setZoneCode(z.getCode());
                dto.setZoneName(z.getNameEn());
            });
        }
        dto.setGeneratedLocationCount(locationCodeRepository.findByFixtureId(f.getId()).size());
        return dto;
    }

    @Transactional
    public FixtureDto createFixture(FixtureDto dto) {
        if (dto.getFixtureCode() == null || dto.getFixtureCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Fixture code cannot be empty");
        }
        String cleanCode = dto.getFixtureCode().trim().toUpperCase();
        if (fixtureRepository.existsByFixtureCodeIgnoreCase(cleanCode)) {
            throw new IllegalArgumentException("Fixture code already exists: " + cleanCode);
        }

        Fixture f = new Fixture();
        f.setId("fix-" + UUID.randomUUID().toString().substring(0, 8));
        f.setFixtureCode(cleanCode);
        f.setFixtureType(dto.getFixtureType() != null ? dto.getFixtureType().toUpperCase() : "GONDOLA");
        f.setAreaType(dto.getAreaType() != null ? dto.getAreaType() : "MAIN");
        f.setZoneId(dto.getZoneId());
        f.setModelNo(dto.getModelNo());
        f.setLengthMm(dto.getLengthMm());
        f.setDepthMm(dto.getDepthMm());
        f.setHeightMm(dto.getHeightMm());
        f.setTempMinC(dto.getTempMinC());
        f.setTempMaxC(dto.getTempMaxC());
        f.setTiers(dto.getTiers() != null ? dto.getTiers() : 1);
        f.setBays(dto.getBays() != null ? dto.getBays() : 1);
        f.setFaces(dto.getFaces() != null ? dto.getFaces().toUpperCase() : "A");
        f.setName(dto.getName());
        f.setNameKm(dto.getNameKm());
        f.setActive(true);
        f.setCreatedAt(LocalDateTime.now());
        f.setUpdatedAt(LocalDateTime.now());

        return FixtureDto.fromEntity(fixtureRepository.save(f));
    }

    @Transactional
    public FixtureDto updateFixture(String id, FixtureDto dto) {
        Fixture f = fixtureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fixture not found with id: " + id));

        if (dto.getFixtureCode() != null && !dto.getFixtureCode().trim().equalsIgnoreCase(f.getFixtureCode())) {
            String newCode = dto.getFixtureCode().trim().toUpperCase();
            if (fixtureRepository.existsByFixtureCodeIgnoreCase(newCode)) {
                throw new IllegalArgumentException("Fixture code already exists: " + newCode);
            }
            f.setFixtureCode(newCode);
        }

        if (dto.getFixtureType() != null) f.setFixtureType(dto.getFixtureType().toUpperCase());
        if (dto.getAreaType() != null) f.setAreaType(dto.getAreaType());
        if (dto.getZoneId() != null) f.setZoneId(dto.getZoneId());
        if (dto.getModelNo() != null) f.setModelNo(dto.getModelNo());
        if (dto.getLengthMm() != null) f.setLengthMm(dto.getLengthMm());
        if (dto.getDepthMm() != null) f.setDepthMm(dto.getDepthMm());
        if (dto.getHeightMm() != null) f.setHeightMm(dto.getHeightMm());
        f.setTempMinC(dto.getTempMinC());
        f.setTempMaxC(dto.getTempMaxC());
        if (dto.getTiers() != null) f.setTiers(dto.getTiers());
        if (dto.getBays() != null) f.setBays(dto.getBays());
        if (dto.getFaces() != null) f.setFaces(dto.getFaces().toUpperCase());
        if (dto.getName() != null) f.setName(dto.getName());
        if (dto.getNameKm() != null) f.setNameKm(dto.getNameKm());
        f.setActive(dto.isActive());
        f.setUpdatedAt(LocalDateTime.now());

        return FixtureDto.fromEntity(fixtureRepository.save(f));
    }

    @Transactional
    public void deleteFixture(String id) {
        if (!fixtureRepository.existsById(id)) {
            throw new IllegalArgumentException("Fixture not found with id: " + id);
        }
        fixtureRepository.deleteById(id);
    }

    @Transactional
    public List<LocationCode> generateLocations(String fixtureId, GenerateLocationsRequest req) {
        Fixture fixture = fixtureRepository.findById(fixtureId)
                .orElseThrow(() -> new IllegalArgumentException("Fixture not found with id: " + fixtureId));

        // 1. Determine zone code
        String zoneCode = req.getZoneCode();
        String zoneName = "General";
        String zoneNameKm = "ទូទៅ";
        if (zoneCode == null || zoneCode.trim().isEmpty()) {
            if (fixture.getZoneId() != null) {
                Zone z = zoneRepository.findById(fixture.getZoneId()).orElse(null);
                if (z != null) {
                    zoneCode = z.getCode();
                    zoneName = z.getNameEn();
                    zoneNameKm = z.getNameKm();
                }
            }
        }
        if (zoneCode == null || zoneCode.trim().isEmpty()) {
            zoneCode = "GRC";
        }
        String cleanZone = canonicalCodeService.cleanZone(zoneCode);

        // 2. Determine bay count and start bay
        int bayCount = (req.getBayCount() != null && req.getBayCount() > 0) ? req.getBayCount() : (fixture.getBays() != null ? fixture.getBays() : 1);
        int startBay = (req.getStartBay() != null && req.getStartBay() > 0) ? req.getStartBay() : 1;

        // 3. Determine faces
        List<String> faces = req.getFaces();
        if (faces == null || faces.isEmpty()) {
            if (fixture.getFaces() != null && !fixture.getFaces().trim().isEmpty()) {
                faces = Arrays.stream(fixture.getFaces().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            } else {
                faces = Collections.singletonList("A");
            }
        }

        // 4. Determine levels (letters A, B, C...)
        List<String> levels = req.getLevels();
        if (levels == null || levels.isEmpty()) {
            int tiers = (fixture.getTiers() != null && fixture.getTiers() > 0) ? fixture.getTiers() : 5;
            levels = new ArrayList<>();
            for (int i = 0; i < tiers; i++) {
                levels.add(String.valueOf((char) ('A' + i)));
            }
        }

        // 5. Positions per shelf
        int positionsPerShelf = (req.getPositionsPerShelf() != null && req.getPositionsPerShelf() > 0) ? req.getPositionsPerShelf() : 1;

        // Temperature class
        String tempClass = "AMBIENT";
        if (fixture.getTempMinC() != null && fixture.getTempMinC() < 0) {
            tempClass = "FROZEN";
        } else if (fixture.getTempMinC() != null && fixture.getTempMinC() <= 10.0) {
            tempClass = "CHILLED";
        }

        String area = "STOCK_ROOM".equalsIgnoreCase(fixture.getAreaType()) ? "STOCK_ROOM" : "STORE";
        String locType = "STOCK_ROOM".equalsIgnoreCase(area) ? "STOCK_ROOM" : "MAIN_STORE";

        List<LocationCode> createdLocations = new ArrayList<>();

        for (int bay = startBay; bay < startBay + bayCount; bay++) {
            for (String face : faces) {
                for (String level : levels) {
                    for (int pos = 1; pos <= positionsPerShelf; pos++) {
                        Integer posVal = (positionsPerShelf > 1) ? pos : null;
                        String canonical = canonicalCodeService.buildCanonicalCode(cleanZone, fixture.getFixtureCode(), face, bay, level, posVal);
                        String staffGuide = canonicalCodeService.buildStaffGuideName(cleanZone, fixture.getFixtureCode(), face, bay, level, posVal);
                        String wbAlias = canonicalCodeService.buildWorkbookAlias(cleanZone, fixture.getFixtureCode(), face, bay, level);

                        // If already exists by canonicalCode, skip
                        if (locationCodeRepository.existsByCanonicalCodeIgnoreCase(canonical)) {
                            continue;
                        }

                        String locId = "loc-" + UUID.randomUUID().toString().substring(0, 8);
                        LocationCode loc = LocationCode.create();
                        loc.setId(locId);
                        loc.setCode(canonical);
                        loc.setFullCode(canonical);
                        loc.setCanonicalCode(canonical);
                        loc.setStore(canonicalCodeService.getStorePrefix());
                        loc.setStoreName("B'Groceries Central");
                        loc.setZone(cleanZone);
                        loc.setZoneName(zoneName);
                        loc.setZoneNameKm(zoneNameKm);
                        loc.setAisle(fixture.getFixtureCode());
                        loc.setBay("B" + canonicalCodeService.formatBay(bay));
                        loc.setShelf(level);
                        loc.setFace(face);
                        loc.setPosition(posVal != null ? String.format("%02d", posVal) : null);
                        loc.setBarcode(canonical);
                        loc.setStaffGuideName(staffGuide);
                        loc.setArea(area);
                        loc.setLocationType(locType);
                        loc.setStatus("ACTIVE");
                        loc.setFixtureId(fixture.getId());
                        loc.setTemperatureClass(tempClass);

                        LocationCode savedLoc = locationCodeRepository.save(loc);

                        // Save aliases
                        aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, canonical, "CANONICAL"));
                        aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, staffGuide, "STAFF_GUIDE"));
                        if (!wbAlias.equalsIgnoreCase(canonical)) {
                            aliasRepository.save(new LocationAlias("alias-" + UUID.randomUUID().toString().substring(0, 8), locId, wbAlias, "WORKBOOK"));
                        }

                        createdLocations.add(savedLoc);
                    }
                }
            }
        }

        return createdLocations;
    }
}
