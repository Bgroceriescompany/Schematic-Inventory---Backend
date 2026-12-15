package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.GenerateStructureRequest;
import com.bgroceries.mapping.dto.MappingStateDto;
import com.bgroceries.mapping.dto.SaveBlockRequest;
import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MappingService {

    private final ZoneRepository zoneRepository;
    private final TableRepository tableRepository;
    private final FloorRepository floorRepository;
    private final BlockRepository blockRepository;
    private final ProductRepository productRepository;
    private final SlotMappingRepository slotMappingRepository;
    private final LocationCodeRepository locationCodeRepository;
    private final StockOnHandRepository stockOnHandRepository;
    private final StockMovementService stockMovementService;

    public MappingService(ZoneRepository zoneRepository,
                          TableRepository tableRepository,
                          FloorRepository floorRepository,
                          BlockRepository blockRepository,
                          ProductRepository productRepository,
                          SlotMappingRepository slotMappingRepository,
                          LocationCodeRepository locationCodeRepository, StockOnHandRepository stockOnHandRepository, StockMovementService stockMovementService) {
        this.zoneRepository = zoneRepository;
        this.tableRepository = tableRepository;
        this.floorRepository = floorRepository;
        this.blockRepository = blockRepository;
        this.productRepository = productRepository;
        this.slotMappingRepository = slotMappingRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.stockOnHandRepository = stockOnHandRepository;
        this.stockMovementService = stockMovementService;
    }

    private String uid() {
        return UUID.randomUUID().toString();
    }

    @Transactional(readOnly = true)
    public MappingStateDto getState() {
        var archived = locationCodeRepository.findAll().stream().filter(loc -> "DELETED".equals(loc.getStatus())).map(LocationCode::getCode).collect(java.util.stream.Collectors.toSet());
        var hiddenBlocks = blockRepository.findAll().stream().filter(block -> archived.contains(block.getCode())).map(Block::getId).collect(java.util.stream.Collectors.toSet());
        return new MappingStateDto(
                zoneRepository.findAll(),
                tableRepository.findAll(),
                floorRepository.findAll(),
                blockRepository.findAll().stream().filter(block -> !hiddenBlocks.contains(block.getId())).toList(),
                productRepository.findAll(),
                slotMappingRepository.findAll().stream().filter(link -> !hiddenBlocks.contains(link.getStoreBlockId()) && !hiddenBlocks.contains(link.getStockBlockId())).toList(),
                locationCodeRepository.findAll().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList()
        );
    }

    @Transactional
    public void generateStructure(GenerateStructureRequest req) {
        String area = req.getArea();
        if (!"STORE".equals(area) && !"STOCK_ROOM".equals(area)) {
            throw new IllegalArgumentException("Invalid area: must be STORE or STOCK_ROOM");
        }
        if (req.getZones() < 1 || req.getZones() > 50 ||
            req.getTables() < 1 || req.getTables() > 50 ||
            req.getFloors() < 1 || req.getFloors() > 50 ||
            req.getBlocks() < 1 || req.getBlocks() > 50) {
            throw new IllegalArgumentException("Quantities must be between 1 and 50");
        }

        List<Zone> existingZones = zoneRepository.findByAreaOrderByNumberAsc(area);
        Map<Integer, Zone> zoneMap = existingZones.stream()
                .collect(Collectors.toMap(Zone::getNumber, z -> z, (a, b) -> a));

        for (int zn = 1; zn <= req.getZones(); zn++) {
            Zone zone = zoneMap.get(zn);
            if (zone == null) {
                zone = new Zone(uid(), area, zn, "Zone " + zn, "តំបន់ " + zn);
                zone = zoneRepository.save(zone);
                zoneMap.put(zn, zone);
            }

            List<StoreTable> existingTables = tableRepository.findByZoneIdOrderByNumberAsc(zone.getId());
            Map<Integer, StoreTable> tableMap = existingTables.stream()
                    .collect(Collectors.toMap(StoreTable::getNumber, t -> t, (a, b) -> a));

            for (int tn = 1; tn <= req.getTables(); tn++) {
                StoreTable table = tableMap.get(tn);
                if (table == null) {
                    table = new StoreTable(uid(), zone.getId(), tn, "T" + tn, "T" + tn, "L", "Table " + tn, "តុ " + tn);
                    table = tableRepository.save(table);
                    tableMap.put(tn, table);
                }

                List<Floor> existingFloors = floorRepository.findByTableIdOrderByNumberAsc(table.getId());
                Map<Integer, Floor> floorMap = existingFloors.stream()
                        .collect(Collectors.toMap(Floor::getNumber, f -> f, (a, b) -> a));

                for (int fn = 1; fn <= req.getFloors(); fn++) {
                    Floor floor = floorMap.get(fn);
                    if (floor == null) {
                        floor = new Floor(uid(), table.getId(), fn, "F" + fn, "F" + fn, "Floor " + fn, "ជាន់ " + fn);
                        floor = floorRepository.save(floor);
                        floorMap.put(fn, floor);
                    }

                    List<Block> existingBlocks = blockRepository.findByFloorIdOrderByNumberAsc(floor.getId());
                    Map<Integer, Block> blockMap = existingBlocks.stream()
                            .collect(Collectors.toMap(Block::getNumber, b -> b, (a, b) -> a));

                    for (int bn = 1; bn <= req.getBlocks(); bn++) {
                        Block block = blockMap.get(bn);
                        if (block == null) {
                            String code = "B" + bn;
                            block = new Block(uid(), floor.getId(), bn, code, code, "S" + bn, "P01", null, null, null, null);
                            blockRepository.save(block);
                            blockMap.put(bn, block);
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // Zone operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<Zone> getAllZones() {
        return zoneRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Zone getZoneById(String id) {
        return zoneRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Zone not found: " + id));
    }

    @Transactional
    public Zone addZone(String area) {
        List<Zone> zones = zoneRepository.findByAreaOrderByNumberAsc(area);
        int max = zones.stream().mapToInt(Zone::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of zones reached");
        Zone z = new Zone(uid(), area, next, "Zone " + next, "តំបន់ " + next);
        return zoneRepository.save(z);
    }

    @Transactional
    public Zone renameZone(String id, String nameEn, String nameKm) {
        Zone z = zoneRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Zone not found"));
        z.setNameEn(nameEn.trim());
        z.setNameKm(nameKm.trim());
        return zoneRepository.save(z);
    }

    @Transactional
    public void deleteZone(String id) {
        List<StoreTable> tables = tableRepository.findByZoneIdOrderByNumberAsc(id);
        for (StoreTable t : tables) {
            deleteTable(t.getId());
        }
        zoneRepository.deleteById(id);
    }

    // ==========================================
    // Table operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<StoreTable> getAllTables() {
        return tableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public StoreTable getTableById(String id) {
        return tableRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Table not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<StoreTable> getTablesByZoneId(String zoneId) {
        return tableRepository.findByZoneIdOrderByNumberAsc(zoneId);
    }

    @Transactional
    public StoreTable addTable(String zoneId) {
        Zone z = zoneRepository.findById(zoneId).orElseThrow(() -> new IllegalArgumentException("Zone not found"));
        List<StoreTable> tables = tableRepository.findByZoneIdOrderByNumberAsc(zoneId);
        int max = tables.stream().mapToInt(StoreTable::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of tables reached");
        StoreTable t = new StoreTable(uid(), zoneId, next, "Table " + next, "T" + next, "L", "Table " + next, "តុ " + next);
        return tableRepository.save(t);
    }

    @Transactional
    public StoreTable renameTable(String id, String nameEn, String nameKm) {
        StoreTable t = tableRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Table not found"));
        t.setNameEn(nameEn.trim());
        t.setNameKm(nameKm.trim());
        return tableRepository.save(t);
    }

    @Transactional
    public void deleteTable(String id) {
        List<Floor> floors = floorRepository.findByTableIdOrderByNumberAsc(id);
        for (Floor f : floors) {
            deleteFloor(f.getId());
        }
        tableRepository.deleteById(id);
    }

    // ==========================================
    // Floor operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<Floor> getAllFloors() {
        return floorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Floor getFloorById(String id) {
        return floorRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Floor not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Floor> getFloorsByTableId(String tableId) {
        return floorRepository.findByTableIdOrderByNumberAsc(tableId);
    }

    @Transactional
    public Floor addFloor(String tableId) {
        tableRepository.findById(tableId).orElseThrow(() -> new IllegalArgumentException("Table not found"));
        List<Floor> floors = floorRepository.findByTableIdOrderByNumberAsc(tableId);
        int max = floors.stream().mapToInt(Floor::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of floors reached");
        Floor f = new Floor(uid(), tableId, next, "F" + next, "F" + next, "Floor " + next, "ជាន់ " + next);
        return floorRepository.save(f);
    }

    @Transactional
    public Floor renameFloor(String id, String nameEn, String nameKm) {
        Floor f = floorRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Floor not found"));
        if (nameEn != null && !nameEn.trim().isEmpty()) f.setNameEn(nameEn.trim());
        if (nameKm != null && !nameKm.trim().isEmpty()) f.setNameKm(nameKm.trim());
        return floorRepository.save(f);
    }

    @Transactional
    public void deleteFloor(String id) {
        List<Block> blocks = blockRepository.findByFloorIdOrderByNumberAsc(id);
        for (Block b : blocks) {
            deleteBlock(b.getId());
        }
        floorRepository.deleteById(id);
    }

    // ==========================================
    // Block operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<Block> getAllBlocks() {
        return blockRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Block getBlockById(String id) {
        return blockRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Block not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Block> getBlocksByFloorId(String floorId) {
        return blockRepository.findByFloorIdOrderByNumberAsc(floorId);
    }

    @Transactional(readOnly = true)
    public Block findBlockByCode(String code) {
        if (code == null) return null;
        String trimmed = code.trim();
        return blockRepository.findByCode(trimmed)
                .or(() -> blockRepository.findByLocationCode(trimmed))
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Block> searchBlocks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return blockRepository.findAll();
        }
        return blockRepository.searchBlocks(query.trim());
    }

    @Transactional
    public Block addBlock(String floorId) {
        floorRepository.findById(floorId).orElseThrow(() -> new IllegalArgumentException("Floor not found"));
        List<Block> blocks = blockRepository.findByFloorIdOrderByNumberAsc(floorId);
        int max = blocks.stream().mapToInt(Block::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of blocks reached");
        String code = "B" + next;
        Block b = new Block(uid(), floorId, next, code, code, "S" + next, "P01", null, null, null, null);
        return blockRepository.save(b);
    }

    @Transactional
    public Block updateBlock(String id, SaveBlockRequest req) {
        Block b = blockRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Block not found: " + id));
        if (req.getCode() != null && !req.getCode().trim().isEmpty()) b.setCode(req.getCode().trim());
        if (req.getLocationCode() != null && !req.getLocationCode().trim().isEmpty()) b.setLocationCode(req.getLocationCode().trim());
        if (req.getCell() != null) b.setCell(req.getCell().trim());
        if (req.getPosition() != null) b.setPosition(req.getPosition().trim());
        if (req.getCategoryDesc() != null) b.setCategoryDesc(req.getCategoryDesc().trim());
        if (req.getCategoryEn() != null) b.setCategoryEn(req.getCategoryEn().trim());
        if (req.getCategoryKm() != null) b.setCategoryKm(req.getCategoryKm().trim());
        if (req.getMainStoreLocationCode() != null) b.setMainStoreLocationCode(req.getMainStoreLocationCode().trim());
        if (req.getStockRoomLocationCode() != null) b.setStockRoomLocationCode(req.getStockRoomLocationCode().trim());
        if (req.getProductId() != null) {
            b.setProductId(req.getProductId().isEmpty() ? null : req.getProductId());
        }
        return blockRepository.save(b);
    }

    @Transactional
    public void deleteBlock(String id) {
        Block block = blockRepository.findById(id).orElse(null);
        List<LocationCode> locations = new java.util.ArrayList<>(locationCodeRepository.findByBlockId(id));
        if (block != null) {
            if (block.getCode() != null) locationCodeRepository.findByCodeIgnoreCase(block.getCode()).ifPresent(locations::add);
            if (block.getLocationCode() != null) locationCodeRepository.findByCodeIgnoreCase(block.getLocationCode()).ifPresent(locations::add);
        }
        for (LocationCode location : locations) prepareLocationDeletion(location);
        locationCodeRepository.deleteAll(locations.stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList());
        slotMappingRepository.findByStoreBlockId(id).ifPresent(slotMappingRepository::delete);
        slotMappingRepository.findByStockBlockId(id).ifPresent(slotMappingRepository::delete);
        blockRepository.deleteById(id);
    }

    @Transactional
    public Block setBlockProduct(String blockId, String productId) {
        Block b = blockRepository.findById(blockId).orElseThrow(() -> new IllegalArgumentException("Block not found"));

        if (slotMappingRepository.existsByStoreBlockId(blockId) || slotMappingRepository.existsByStockBlockId(blockId)) {
            throw new IllegalArgumentException("Block is mapped. Delete the mapping first.");
        }

        if (productId != null && !productId.isEmpty()) {
            if (!productRepository.existsById(productId)) {
                throw new IllegalArgumentException("Product not found");
            }
            b.setProductId(productId);
        } else {
            b.setProductId(null);
        }

        Block saved = blockRepository.save(b);

        // Also synchronize LocationCode entity if matching blockId or code exists
        try {
            List<LocationCode> locs = locationCodeRepository.findByBlockId(blockId);
            if (locs.isEmpty() && b.getCode() != null) {
                locationCodeRepository.findByCode(b.getCode()).ifPresent(locs::add);
            }
            for (LocationCode loc : locs) {
                loc.setProductId(b.getProductId());
                locationCodeRepository.save(loc);
            }
        } catch (Exception ignored) {}

        // Also update product's mainStoreLocationCode or stockRoomLocationCode
        try {
            if (productId != null && !productId.isEmpty()) {
                String blockCode = b.getCode() != null ? b.getCode() : b.getLocationCode();
                boolean isStockRoom = isStockRoomAreaOrCode(null, blockCode);
                productRepository.findById(productId).ifPresent(prod -> {
                    if (isStockRoom) {
                        prod.setStockRoomLocationCode(blockCode);
                    } else {
                        prod.setMainStoreLocationCode(blockCode);
                    }
                    productRepository.save(prod);
                });
            }
        } catch (Exception ignored) {}

        return saved;
    }

    // ==========================================
    // Product operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(String id) {
        return productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return productRepository.findAll();
        }
        return productRepository.searchProducts(query.trim());
    }

    @Transactional(readOnly = true)
    public Product findProductBySku(String sku) {
        if (sku == null) return null;
        return productRepository.findBySku(sku.trim().toUpperCase()).orElse(null);
    }

    @Transactional(readOnly = true)
    public Product findProductByBarcode(String barcode) {
        if (barcode == null) return null;
        return productRepository.findByBarcode(barcode.trim()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Product> findProductsByMainStoreLocationCode(String code) {
        if (code == null || code.isBlank()) return Collections.emptyList();
        return productRepository.findByMainStoreLocationCode(code.trim());
    }

    @Transactional(readOnly = true)
    public List<Product> findProductsByStockRoomLocationCode(String code) {
        if (code == null || code.isBlank()) return Collections.emptyList();
        return productRepository.findByStockRoomLocationCode(code.trim());
    }

    @Transactional(readOnly = true)
    public List<Product> findProductsByLocationCode(String code) {
        if (code == null || code.isBlank()) return Collections.emptyList();
        String trimmed = code.trim();
        List<Product> list = new ArrayList<>(productRepository.findByMainStoreLocationCode(trimmed));
        for (Product p : productRepository.findByStockRoomLocationCode(trimmed)) {
            if (!list.contains(p)) list.add(p);
        }
        return list;
    }

    @Transactional
    public Product saveProduct(SaveProductRequest req) {
        String sku = req.getSku() != null ? req.getSku().trim().toUpperCase() : "";
        if (sku.isEmpty()) {
            sku = "PRD-" + System.currentTimeMillis();
        }

        String nameEn = req.getNameEn() != null ? req.getNameEn().trim() : "";
        String nameKm = req.getNameKm() != null ? req.getNameKm().trim() : "";

        if (nameEn.isEmpty() && nameKm.isEmpty()) {
            throw new IllegalArgumentException("Product description/name is required");
        }
        if (nameEn.isEmpty()) {
            nameEn = nameKm;
        }
        if (nameKm.isEmpty()) {
            nameKm = nameEn;
        }

        Product p;
        if (req.getId() == null || req.getId().isEmpty()) {
            if (productRepository.existsBySku(sku)) {
                throw new IllegalArgumentException("This SKU already exists: " + sku);
            }
            p = new Product(uid(), sku, nameEn, nameKm);
        } else {
            p = productRepository.findForUpdateById(req.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (productRepository.existsBySkuAndIdNot(sku, req.getId())) {
                throw new IllegalArgumentException("This SKU already exists: " + sku);
            }
            p.setSku(sku);
            p.setNameEn(nameEn);
            p.setNameKm(nameKm);
        }

        if (req.getCategory() != null) p.setCategory(req.getCategory());
        if (req.getCategoryDesc() != null) p.setCategoryDesc(req.getCategoryDesc());
        if (req.getBarcode() != null) p.setBarcode(req.getBarcode());
        if (req.getPrice() != null) p.setPrice(req.getPrice());
        p.updateCatalogFields(req.getCatalogFields());
        if (req.getUnit() != null) p.setUnit(req.getUnit());
        // Catalog edits must never overwrite the stock ledger (including stale form values).
        if (req.getId() == null || req.getId().isEmpty()) p.setStockQty(0);
        if (req.getImage() != null) p.setImage(req.getImage());
        if (req.getStatus() != null) p.setStatus(req.getStatus());
        if (req.getMainStoreLocationCode() != null) p.setMainStoreLocationCode(req.getMainStoreLocationCode());
        if (req.getStockRoomLocationCode() != null) p.setStockRoomLocationCode(req.getStockRoomLocationCode());

        return productRepository.save(p);
    }

    @Transactional
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            return;
        }

        // 1. Unassign from blocks in planogram
        List<Block> blocks = blockRepository.findByProductId(id);
        if (blocks != null && !blocks.isEmpty()) {
            for (Block b : blocks) {
                b.setProductId(null);
                blockRepository.save(b);
            }
        }

        // 2. Remove slot mappings for this product
        List<SlotMapping> mappings = slotMappingRepository.findByProductId(id);
        if (mappings != null && !mappings.isEmpty()) {
            slotMappingRepository.deleteAll(mappings);
        }

        // 3. Delete product entity (DB foreign key CASCADE cleans up stock_on_hand, stock_movement, count_line)
        productRepository.deleteById(id);
    }

    // ==========================================
    // Slot mapping operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<SlotMapping> getAllMappings() {
        return slotMappingRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SlotMapping getMappingById(String id) {
        return slotMappingRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Mapping not found: " + id));
    }

    @Transactional
    public SlotMapping createMapping(String storeBlockId, String stockBlockId) {
        if (storeBlockId == null || stockBlockId == null) {
            throw new IllegalArgumentException("Select both a store block and a stock room slot");
        }
        Block storeB = blockRepository.findById(storeBlockId)
                .orElseThrow(() -> new IllegalArgumentException("Store block not found"));
        Block stockB = blockRepository.findById(stockBlockId)
                .orElseThrow(() -> new IllegalArgumentException("Stock block not found"));

        if (storeB.getProductId() == null) {
            throw new IllegalArgumentException("The store block has no product assigned");
        }

        if (slotMappingRepository.existsByStoreBlockId(storeBlockId) || slotMappingRepository.existsByStockBlockId(stockBlockId)) {
            throw new IllegalArgumentException("One of these locations is already mapped");
        }

        if (stockB.getProductId() != null && !stockB.getProductId().equals(storeB.getProductId())) {
            throw new IllegalArgumentException("The stock room slot holds a different product");
        }

        // Auto-generate code MS-01, MS-02
        List<SlotMapping> all = slotMappingRepository.findAll();
        int maxCode = all.stream()
                .map(SlotMapping::getCode)
                .filter(c -> c.startsWith("MS-"))
                .mapToInt(c -> {
                    try { return Integer.parseInt(c.replace("MS-", "")); }
                    catch (Exception e) { return 0; }
                })
                .max().orElse(0);

        String code = String.format("MS-%02d", maxCode + 1);

        String mainStoreCode = storeB.getCode() != null ? storeB.getCode() : storeB.getLocationCode();
        String stockRoomCode = stockB.getCode() != null ? stockB.getCode() : stockB.getLocationCode();

        // Assign product and link location codes on stock block
        stockB.setProductId(storeB.getProductId());
        stockB.setMainStoreLocationCode(mainStoreCode);
        stockB.setStockRoomLocationCode(stockRoomCode);
        blockRepository.save(stockB);

        // Link location codes on store block
        storeB.setStockRoomLocationCode(stockRoomCode);
        storeB.setMainStoreLocationCode(mainStoreCode);
        blockRepository.save(storeB);

        try {
            List<LocationCode> sLocs = locationCodeRepository.findByBlockId(stockBlockId);
            if (sLocs.isEmpty() && stockB.getCode() != null) {
                locationCodeRepository.findByCode(stockB.getCode()).ifPresent(sLocs::add);
            }
            for (LocationCode loc : sLocs) {
                loc.setProductId(stockB.getProductId());
                loc.setMainStoreLocationCode(mainStoreCode);
                locationCodeRepository.save(loc);
            }

            List<LocationCode> stLocs = locationCodeRepository.findByBlockId(storeBlockId);
            if (stLocs.isEmpty() && storeB.getCode() != null) {
                locationCodeRepository.findByCode(storeB.getCode()).ifPresent(stLocs::add);
            }
            for (LocationCode loc : stLocs) {
                loc.setStockRoomLocationCode(stockRoomCode);
                locationCodeRepository.save(loc);
            }
        } catch (Exception ignored) {}

        // Also update product's mainStoreLocationCode and stockRoomLocationCode
        try {
            if (storeB.getProductId() != null) {
                productRepository.findById(storeB.getProductId()).ifPresent(prod -> {
                    prod.setMainStoreLocationCode(mainStoreCode);
                    prod.setStockRoomLocationCode(stockRoomCode);
                    productRepository.save(prod);
                });
            }
        } catch (Exception ignored) {}

        SlotMapping mapping = new SlotMapping(uid(), code, storeBlockId, stockBlockId, storeB.getProductId(), mainStoreCode, stockRoomCode);
        return slotMappingRepository.save(mapping);
    }

    @Transactional
    public void deleteMapping(String id) {
        slotMappingRepository.deleteById(id);
    }

    // ==========================================
    // Reset and Import operations
    // ==========================================
    @Transactional
    public void resetAll() {
        slotMappingRepository.deleteAll();
        locationCodeRepository.deleteAll();
        blockRepository.deleteAll();
        floorRepository.deleteAll();
        tableRepository.deleteAll();
        zoneRepository.deleteAll();
        productRepository.deleteAll();
    }

    private boolean isStockRoomAreaOrCode(String area, String code) {
        if ("STOCK_ROOM".equalsIgnoreCase(area) || "WAREHOUSE".equalsIgnoreCase(area)) {
            return true;
        }
        if ("STORE".equalsIgnoreCase(area)) {
            return false;
        }
        if (code != null) {
            String upper = code.trim().toUpperCase();
            if (upper.startsWith("SR-") || upper.equals("SR-WAREHOUSE") || upper.matches("^R\\d+[-_].*") || upper.matches("^R\\d+$")) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void resetArea(String area) {
        if (area == null || area.trim().isEmpty() || "ALL".equalsIgnoreCase(area.trim())) {
            resetAll();
            return;
        }

        boolean isStore = "STORE".equalsIgnoreCase(area.trim());
        boolean isStockRoom = "STOCK_ROOM".equalsIgnoreCase(area.trim());

        if (!isStore && !isStockRoom) {
            throw new IllegalArgumentException("Unsupported reset area: " + area);
        }

        List<Zone> allZones = zoneRepository.findAll();
        List<Zone> targetZones = allZones.stream().filter(z -> {
            if ("WAREHOUSE".equalsIgnoreCase(z.getArea())) return false;
            boolean sr = isStockRoomAreaOrCode(z.getArea(), z.getCode());
            return isStore ? !sr : sr;
        }).collect(Collectors.toList());

        Set<String> targetZoneIds = targetZones.stream().map(Zone::getId).collect(Collectors.toSet());
        List<StoreTable> allTables = tableRepository.findAll();
        List<StoreTable> targetTables = allTables.stream().filter(t -> targetZoneIds.contains(t.getZoneId())).collect(Collectors.toList());
        Set<String> targetTableIds = targetTables.stream().map(StoreTable::getId).collect(Collectors.toSet());

        List<Floor> allFloors = floorRepository.findAll();
        List<Floor> targetFloors = allFloors.stream().filter(f -> targetTableIds.contains(f.getTableId())).collect(Collectors.toList());
        Set<String> targetFloorIds = targetFloors.stream().map(Floor::getId).collect(Collectors.toSet());

        List<Block> allBlocks = blockRepository.findAll();
        List<Block> targetBlocks = allBlocks.stream().filter(b -> {
            if (targetFloorIds.contains(b.getFloorId())) return true;
            // Existing hierarchy determines the area, including Warehouse.
            if (allFloors.stream().anyMatch(f -> f.getId().equals(b.getFloorId()))) return false;
            String code = b.getCode() != null ? b.getCode() : b.getLocationCode();
            if (code != null && code.toUpperCase().startsWith("WH-")) return false;
            boolean sr = isStockRoomAreaOrCode(null, code);
            return isStore ? !sr : sr;
        }).collect(Collectors.toList());
        Set<String> targetBlockIds = targetBlocks.stream().map(Block::getId).collect(Collectors.toSet());

        // Delete slot mappings
        List<SlotMapping> allMappings = slotMappingRepository.findAll();
        List<SlotMapping> targetMappings = allMappings.stream()
                .filter(m -> targetBlockIds.contains(m.getStoreBlockId()) || targetBlockIds.contains(m.getStockBlockId()))
                .collect(Collectors.toList());
        if (!targetMappings.isEmpty()) {
            slotMappingRepository.deleteAll(targetMappings);
        }

        // Delete blocks, floors, tables, zones
        if (!targetBlocks.isEmpty()) blockRepository.deleteAll(targetBlocks);
        if (!targetFloors.isEmpty()) floorRepository.deleteAll(targetFloors);
        if (!targetTables.isEmpty()) tableRepository.deleteAll(targetTables);
        if (!targetZones.isEmpty()) zoneRepository.deleteAll(targetZones);

        // Delete location codes
        List<LocationCode> allLocs = locationCodeRepository.findAll();
        List<LocationCode> targetLocs = allLocs.stream().filter(l -> {
            if ("WAREHOUSE".equalsIgnoreCase(l.getArea())) return false;
            boolean sr = isStockRoomAreaOrCode(l.getArea(), l.getCode());
            return isStore ? !sr : sr;
        }).collect(Collectors.toList());
        if (!targetLocs.isEmpty()) {
            locationCodeRepository.deleteAll(targetLocs);
        }
    }

    @Transactional
    public void importState(MappingStateDto state) {
        resetAll();
        if (state.getZones() != null && !state.getZones().isEmpty()) {
            zoneRepository.saveAll(state.getZones());
        }
        if (state.getTables() != null && !state.getTables().isEmpty()) {
            tableRepository.saveAll(state.getTables());
        }
        if (state.getFloors() != null && !state.getFloors().isEmpty()) {
            floorRepository.saveAll(state.getFloors());
        }
        if (state.getProducts() != null && !state.getProducts().isEmpty()) {
            productRepository.saveAll(state.getProducts());
        }
        if (state.getBlocks() != null && !state.getBlocks().isEmpty()) {
            blockRepository.saveAll(state.getBlocks());
        }
        if (state.getMappings() != null && !state.getMappings().isEmpty()) {
            slotMappingRepository.saveAll(state.getMappings());
        }
        if (state.getLocationCodes() != null && !state.getLocationCodes().isEmpty()) {
            locationCodeRepository.saveAll(state.getLocationCodes());
        } else if (state.getBlocks() != null && !state.getBlocks().isEmpty()) {
            List<LocationCode> autoLocs = new ArrayList<>();
            for (Block b : state.getBlocks()) {
                String code = b.getCode() != null ? b.getCode() : b.getLocationCode();
                if (code != null) {
                    boolean sr = isStockRoomAreaOrCode(null, code);
                    LocationCode loc = LocationCode.create(
                        "loc-" + b.getId(),
                        code,
                        code,
                        "BG01",
                        "សាខាទី១",
                        null, null, null,
                        null, null, null,
                        null, null,
                        b.getCell(), b.getCell(),
                        b.getPosition(),
                        b.getCategoryDesc(),
                        b.getCategoryEn(),
                        b.getCategoryKm(),
                        code,
                        null,
                        sr ? "STOCK_ROOM" : "STORE",
                        "ACTIVE",
                        b.getId(),
                        b.getProductId()
                    );
                    autoLocs.add(loc);
                }
            }
            if (!autoLocs.isEmpty()) {
                locationCodeRepository.saveAll(autoLocs);
            }
        }
    }

    // ==========================================
    // Seed default Planogram data
    // ==========================================
    @Transactional
    public void seedDefaultData() {
        resetAll();
        try {
            InputStream is = getClass().getResourceAsStream("/planogramRaw.json");
            if (is != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(is);
                if (root.isArray() && root.size() > 0) {
                    seedFromPlanogramJson(root);
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not load planogramRaw.json: " + e.getMessage());
        }
    }

    private void seedFromPlanogramJson(JsonNode root) {
        Map<String, Zone> zoneMap = new LinkedHashMap<>();
        List<Zone> zonesToSave = new ArrayList<>();
        int zNum = 1;

        Map<String, StoreTable> tableMap = new LinkedHashMap<>();
        List<StoreTable> tablesToSave = new ArrayList<>();
        int tNum = 1;

        Map<String, Floor> floorMap = new LinkedHashMap<>();
        List<Floor> floorsToSave = new ArrayList<>();
        int fNum = 1;

        List<Block> blocksToSave = new ArrayList<>();
        List<LocationCode> locationCodesToSave = new ArrayList<>();
        int bNum = 1;

        for (JsonNode node : root) {
            String zoneKey = node.path("zone").asText();
            String zoneName = node.path("zoneName").asText(zoneKey);
            String zoneNameKm = node.path("zoneNameKm").asText(zoneName);
            String round = node.path("round").asText("R01");
            String side = node.path("side").asText("L");
            String bay = node.path("block").asText("B01");
            String code = node.path("code").asText();
            String catDesc = node.path("categoryDesc").asText();
            String cell = node.path("cell").asText();
            String position = node.path("position").asText();
            String catEn = node.path("categoryEn").asText(catDesc);
            String catKm = node.path("categoryKm").asText(catDesc);
            String barcode = node.hasNonNull("barcode") ? node.path("barcode").asText() : code;
            String remark = node.hasNonNull("remark") ? node.path("remark").asText() : "";
            String store = node.hasNonNull("store") ? node.path("store").asText("BG01") : "BG01";
            String storeName = node.hasNonNull("storeName") ? node.path("storeName").asText("សាខាទី១") : "សាខាទី១";

            Zone zone = zoneMap.get(zoneKey);
            if (zone == null) {
                String zid = "zone-" + zoneKey.toLowerCase().replaceAll("[^a-z0-9]", "");
                zone = new Zone(zid, "STORE", zNum++, zoneKey, zoneKey + " - " + zoneName, zoneKey + " - " + zoneNameKm);
                zoneMap.put(zoneKey, zone);
                zonesToSave.add(zone);
            }

            String tKey = zone.getId() + "__" + round + "__" + side;
            StoreTable table = tableMap.get(tKey);
            if (table == null) {
                String tid = "tbl-" + zone.getCode().toLowerCase().replaceAll("[^a-z0-9]", "") + "-" + round.toLowerCase() + "-" + side.toLowerCase();
                String sideLabel = "L".equalsIgnoreCase(side) ? "Left" : "Right";
                String sideKm = "L".equalsIgnoreCase(side) ? "ឆ្វេង" : "ស្តាំ";
                table = new StoreTable(tid, zone.getId(), tNum++, round + "-" + side, round, side, "Round " + round + " (" + sideLabel + ")", "ជួរ " + round + " (" + sideKm + ")");
                tableMap.put(tKey, table);
                tablesToSave.add(table);
            }

            String fKey = table.getId() + "__" + bay;
            Floor floor = floorMap.get(fKey);
            if (floor == null) {
                String fid = "flr-" + table.getId() + "-" + bay.toLowerCase();
                floor = new Floor(fid, table.getId(), fNum++, bay, bay, "Block " + bay, "ប្លុក " + bay);
                floorMap.put(fKey, floor);
                floorsToSave.add(floor);
            }

            String bid = "blk-" + code.toLowerCase().replaceAll("[^a-z0-9]", "-");
            Block blk = new Block(bid, floor.getId(), bNum++, code, code, cell, position, catDesc, catEn, catKm, null);
            blocksToSave.add(blk);

            LocationCode loc = LocationCode.create(
                "loc-" + (code != null ? code.toLowerCase().replaceAll("[^a-z0-9]", "-") : uid()),
                code,
                code,
                store,
                storeName,
                zoneKey,
                zoneName,
                zoneNameKm,
                round,
                round,
                side,
                bay,
                bay,
                cell,
                cell,
                position,
                catDesc,
                catEn,
                catKm,
                barcode,
                remark,
                "STORE",
                "ACTIVE",
                bid,
                null
            );
            locationCodesToSave.add(loc);
        }

        zoneRepository.saveAll(zonesToSave);
        tableRepository.saveAll(tablesToSave);
        floorRepository.saveAll(floorsToSave);
        blockRepository.saveAll(blocksToSave);

        // Realistic Stock Room Structure
        String[][] stockDefs = {
            {"SR-GRC", "Grocery Reserve (SR)", "ស្តុកទំនិញស្ងួត"},
            {"SR-PERA", "Cold Room - Perishable (SR)", "បន្ទប់ត្រជាក់ បន្លែ ផ្លែឈើ"},
            {"SR-DD", "Dairy & Chilled Storage (SR)", "ស្តុកទឹកដោះគោ និងត្រជាក់"},
            {"SR-HBC", "Health & Beauty Storage (SR)", "ស្តុកគ្រឿងសម្អាង និងថែទាំ"},
            {"SR-NF", "Non-Food Storage (SR)", "ស្តុកសម្ភារៈប្រើប្រាស់"}
        };
        List<Zone> sZones = new ArrayList<>();
        List<StoreTable> sTables = new ArrayList<>();
        List<Floor> sFloors = new ArrayList<>();
        List<Block> sBlocks = new ArrayList<>();

        for (String[] def : stockDefs) {
            String szId = "stock-zone-" + def[0].toLowerCase();
            Zone sz = new Zone(szId, "STOCK_ROOM", zNum++, def[0], def[1], def[2]);
            sZones.add(sz);

            for (int r = 1; r <= 2; r++) {
                String stId = "stock-tbl-" + def[0].toLowerCase() + "-r" + r;
                StoreTable st = new StoreTable(stId, sz.getId(), tNum++, "RACK-0" + r, "R" + r, "BOTH", "Rack " + r, "ធ្នើរ " + r);
                sTables.add(st);

                for (int lvl = 1; lvl <= 4; lvl++) {
                    String sfId = "stock-flr-" + st.getId() + "-lvl" + lvl;
                    Floor sf = new Floor(sfId, st.getId(), fNum++, "LVL-" + lvl, "LVL-" + lvl, "Level " + lvl, "ជាន់ទី " + lvl);
                    sFloors.add(sf);

                    for (int bin = 1; bin <= 4; bin++) {
                        String sbId = "stock-blk-" + sf.getId() + "-bin" + bin;
                        String binCode = def[0] + "-R0" + r + "-L" + lvl + "-B0" + bin;
                        Block sb = new Block(sbId, sf.getId(), bNum++, binCode, binCode, "S0" + bin, "P01", def[1], def[1], def[2], null);
                        sBlocks.add(sb);

                        LocationCode stockLoc = LocationCode.create(
                            "loc-" + sbId,
                            binCode,
                            binCode,
                            "BG01",
                            "សាខាទី១ (B' Groceries Hyperstore)",
                            def[0],
                            def[1],
                            def[2],
                            "R0" + r,
                            "R0" + r,
                            "BOTH",
                            "B0" + bin,
                            "B0" + bin,
                            "LVL-" + lvl,
                            "S0" + bin,
                            "P01",
                            def[1],
                            def[1],
                            def[2],
                            binCode,
                            "Stock Room Reserve Rack",
                            "STOCK_ROOM",
                            "ACTIVE",
                            sbId,
                            null
                        );
                        locationCodesToSave.add(stockLoc);
                    }
                }
            }
        }
        zoneRepository.saveAll(sZones);
        tableRepository.saveAll(sTables);
        floorRepository.saveAll(sFloors);
        blockRepository.saveAll(sBlocks);
        locationCodeRepository.saveAll(locationCodesToSave);

        // Initial refill mappings
        List<SlotMapping> mappings = new ArrayList<>();
        int mapCount = Math.min(sBlocks.size(), 25);
        for (int i = 0; i < mapCount; i++) {
            Block storeB = blocksToSave.get(i);
            Block stockB = sBlocks.get(i);
            if (storeB.getProductId() != null) {
                stockB.setProductId(storeB.getProductId());
                storeB.setStockRoomLocationCode(stockB.getCode());
                stockB.setMainStoreLocationCode(storeB.getCode());
                blockRepository.save(stockB);
                blockRepository.save(storeB);
                mappings.add(new SlotMapping(uid(), "MS-" + String.format("%02d", i + 1), storeB.getId(), stockB.getId(), storeB.getProductId(), storeB.getCode(), stockB.getCode()));
            }
        }
        slotMappingRepository.saveAll(mappings);
    }

    // ==========================================
    // LocationCode operations
    // ==========================================
    @Transactional(readOnly = true)
    public List<LocationCode> getAllLocationCodes() {
        return locationCodeRepository.findAll().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getLocationCodesByArea(String area) {
        if (area == null || area.isBlank() || "ALL".equalsIgnoreCase(area)) {
            return locationCodeRepository.findAll().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
        }
        return locationCodeRepository.findByAreaOrderByCodeAsc(area).stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public LocationCode getLocationCodeById(String id) {
        return locationCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Location code not found: " + id));
    }

    @Transactional(readOnly = true)
    public LocationCode getLocationCodeByCode(String code) {
        return locationCodeRepository.findByCode(code)
                .or(() -> locationCodeRepository.findByFullCode(code))
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<LocationCode> searchLocationCodes(String query) {
        if (query == null || query.isBlank()) {
            return locationCodeRepository.findAll().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
        }
        return locationCodeRepository.search(query.trim());
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getLocationCodesByMainStoreLocation(String mainStoreCode) {
        if (mainStoreCode == null || mainStoreCode.isBlank()) return Collections.emptyList();
        return locationCodeRepository.findByMainStoreLocationCode(mainStoreCode.trim());
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getLocationCodesByStockRoomLocation(String stockRoomCode) {
        if (stockRoomCode == null || stockRoomCode.isBlank()) return Collections.emptyList();
        return locationCodeRepository.findByStockRoomLocationCode(stockRoomCode.trim());
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getMainStoreLocationCodes() {
        return locationCodeRepository.findMainStoreLocations().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public List<LocationCode> getStockRoomLocationCodes() {
        return locationCodeRepository.findStockRoomLocations().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public List<LocationCode> searchMainStoreLocationCodes(String query) {
        if (query == null || query.isBlank()) {
            return locationCodeRepository.findMainStoreLocations().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
        }
        return locationCodeRepository.searchMainStoreLocations(query.trim()).stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public List<LocationCode> searchStockRoomLocationCodes(String query) {
        if (query == null || query.isBlank()) {
            return locationCodeRepository.findStockRoomLocations().stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
        }
        return locationCodeRepository.searchStockRoomLocations(query.trim()).stream().filter(loc -> !"DELETED".equals(loc.getStatus())).toList();
    }

    @Transactional
    public LocationCode saveMainStoreLocationCode(LocationCode loc) {
        loc.setArea(LocationCode.AREA_MAIN_STORE);
        loc.setLocationType(LocationCode.TYPE_MAIN_STORE);
        return saveLocationCode(loc);
    }

    @Transactional
    public LocationCode saveStockRoomLocationCode(LocationCode loc) {
        loc.setArea(LocationCode.AREA_STOCK_ROOM);
        loc.setLocationType(LocationCode.TYPE_STOCK_ROOM);
        return saveLocationCode(loc);
    }

    @Transactional
    public LocationCode saveLocationCode(LocationCode loc) {
        if (loc.getId() == null || loc.getId().isBlank()) {
            loc.setId("loc-" + (loc.getCode() != null ? loc.getCode().toLowerCase().replaceAll("[^a-z0-9]", "-") : uid()));
        }
        locationCodeRepository.findById(loc.getId()).ifPresent(existing -> {
            if (!LocationCode.normalizeArea(existing.getArea()).equals(LocationCode.normalizeArea(loc.getArea()))) {
                throw new IllegalArgumentException("Location ID belongs to " + existing.getArea() + ". Create a new location for another area.");
            }
        });
        if (loc.isMainStore()) {
            if (loc.getMainStoreLocationCode() == null || loc.getMainStoreLocationCode().isBlank()) {
                loc.setMainStoreLocationCode(loc.getCode());
            }
        } else if (loc.isStockRoom()) {
            if (loc.getStockRoomLocationCode() == null || loc.getStockRoomLocationCode().isBlank()) {
                loc.setStockRoomLocationCode(loc.getCode());
            }
        }
        if (loc.getMainStoreLocationCode() != null && loc.getLinkedStoreLocation() == null) {
            loc.setLinkedStoreLocation(loc.getMainStoreLocationCode());
        }
        if (loc.getStockRoomLocationCode() != null && loc.getLinkedStockRoom() == null) {
            loc.setLinkedStockRoom(loc.getStockRoomLocationCode());
        }
        return locationCodeRepository.save(loc);
    }

    private void prepareLocationDeletion(LocationCode location) {
        if ("DELETED".equals(location.getStatus())) return;
        long transferred = stockMovementService.evacuateDeletedLocation(location);
        if (transferred > 0) {
            location.setStatus("DELETED");
            location.setRemark("Deleted location " + location.getCode() + ": " + transferred + " units automatically transferred to Receiving Stage.");
            locationCodeRepository.save(location);
            return;
        }
        var balances = stockOnHandRepository.findForUpdateByLocationId(location.getId());
        long quantity = balances.stream().filter(row -> row.getQty() != null).mapToLong(row -> row.getQty()).sum();
        if (balances.stream().anyMatch(row -> row.getQty() == null || row.getQty() != 0)) {
            throw new IllegalArgumentException("Cannot delete " + location.getCode() + ": it has stock balances (total " + quantity
                    + "). Transfer or adjust its stock to zero first, or mark the location inactive.");
        }
        if (!balances.isEmpty()) {
            stockOnHandRepository.deleteAll(balances);
            stockOnHandRepository.flush();
        }
        location.setStatus("DELETED");
        location.setRemark("Deleted location " + location.getCode() + ".");
        locationCodeRepository.save(location);
    }

    @Transactional
    public String deleteLocationCode(String id) {
        LocationCode location = locationCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Location not found"));
        prepareLocationDeletion(location);
        if ("DELETED".equals(location.getStatus())) return location.getRemark();
        java.util.Set<String> blockIds = new java.util.HashSet<>();
        if (location.getBlockId() != null && blockRepository.existsById(location.getBlockId())) blockIds.add(location.getBlockId());
        if (location.getCode() != null) {
            blockRepository.findByCode(location.getCode()).ifPresent(b -> blockIds.add(b.getId()));
            blockRepository.findByLocationCode(location.getCode()).ifPresent(b -> blockIds.add(b.getId()));
        }
        for (String blockId : blockIds) deleteBlock(blockId);
        if (locationCodeRepository.existsById(id)) locationCodeRepository.deleteById(id);
        return "Location deleted.";
    }

    @Transactional(readOnly = true)
    public LocationCode getLocationCodeById(String id, String area) {
        LocationCode location = getLocationCodeById(id);
        if (!LocationCode.normalizeArea(area).equals(location.getArea())) {
            throw new IllegalArgumentException("Location does not belong to " + area);
        }
        return location;
    }

    @Transactional(readOnly = true)
    public LocationCode getLocationCodeByCode(String code, String area) {
        LocationCode location = getLocationCodeByCode(code);
        return location != null && LocationCode.normalizeArea(area).equals(location.getArea()) ? location : null;
    }

    @Transactional
    public String deleteLocationCode(String id, String area) {
        getLocationCodeById(id, area);
        return deleteLocationCode(id);
    }

    @Transactional
    public LocationCode saveWarehouseLocationCode(LocationCode location) {
        location.setArea(LocationCode.AREA_WAREHOUSE);
        return saveLocationCode(location);
    }
}
