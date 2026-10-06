package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.GenerateStructureRequest;
import com.bgroceries.mapping.dto.MappingStateDto;
import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public MappingService(ZoneRepository zoneRepository,
                          TableRepository tableRepository,
                          FloorRepository floorRepository,
                          BlockRepository blockRepository,
                          ProductRepository productRepository,
                          SlotMappingRepository slotMappingRepository) {
        this.zoneRepository = zoneRepository;
        this.tableRepository = tableRepository;
        this.floorRepository = floorRepository;
        this.blockRepository = blockRepository;
        this.productRepository = productRepository;
        this.slotMappingRepository = slotMappingRepository;
    }

    private String uid() {
        return UUID.randomUUID().toString();
    }

    @Transactional(readOnly = true)
    public MappingStateDto getState() {
        return new MappingStateDto(
                zoneRepository.findAll(),
                tableRepository.findAll(),
                floorRepository.findAll(),
                blockRepository.findAll(),
                productRepository.findAll(),
                slotMappingRepository.findAll()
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
                    table = new StoreTable(uid(), zone.getId(), tn, "Table " + tn, "តុ " + tn);
                    table = tableRepository.save(table);
                    tableMap.put(tn, table);
                }

                List<Floor> existingFloors = floorRepository.findByTableIdOrderByNumberAsc(table.getId());
                Map<Integer, Floor> floorMap = existingFloors.stream()
                        .collect(Collectors.toMap(Floor::getNumber, f -> f, (a, b) -> a));

                for (int fn = 1; fn <= req.getFloors(); fn++) {
                    Floor floor = floorMap.get(fn);
                    if (floor == null) {
                        floor = new Floor(uid(), table.getId(), fn);
                        floor = floorRepository.save(floor);
                        floorMap.put(fn, floor);
                    }

                    List<Block> existingBlocks = blockRepository.findByFloorIdOrderByNumberAsc(floor.getId());
                    Map<Integer, Block> blockMap = existingBlocks.stream()
                            .collect(Collectors.toMap(Block::getNumber, b -> b, (a, b) -> a));

                    for (int bn = 1; bn <= req.getBlocks(); bn++) {
                        Block block = blockMap.get(bn);
                        if (block == null) {
                            block = new Block(uid(), floor.getId(), bn, null);
                            blockRepository.save(block);
                            blockMap.put(bn, block);
                        }
                    }
                }
            }
        }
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

    @Transactional
    public StoreTable addTable(String zoneId) {
        Zone z = zoneRepository.findById(zoneId).orElseThrow(() -> new IllegalArgumentException("Zone not found"));
        List<StoreTable> tables = tableRepository.findByZoneIdOrderByNumberAsc(zoneId);
        int max = tables.stream().mapToInt(StoreTable::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of tables reached");
        StoreTable t = new StoreTable(uid(), zoneId, next, "Table " + next, "តុ " + next);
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

    @Transactional
    public Floor addFloor(String tableId) {
        tableRepository.findById(tableId).orElseThrow(() -> new IllegalArgumentException("Table not found"));
        List<Floor> floors = floorRepository.findByTableIdOrderByNumberAsc(tableId);
        int max = floors.stream().mapToInt(Floor::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of floors reached");
        Floor f = new Floor(uid(), tableId, next);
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

    @Transactional
    public Block addBlock(String floorId) {
        floorRepository.findById(floorId).orElseThrow(() -> new IllegalArgumentException("Floor not found"));
        List<Block> blocks = blockRepository.findByFloorIdOrderByNumberAsc(floorId);
        int max = blocks.stream().mapToInt(Block::getNumber).max().orElse(0);
        int next = max + 1;
        if (next > 50) throw new IllegalArgumentException("Maximum number of blocks reached");
        Block b = new Block(uid(), floorId, next, null);
        return blockRepository.save(b);
    }

    @Transactional
    public void deleteBlock(String id) {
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

        return blockRepository.save(b);
    }

    @Transactional
    public Product saveProduct(SaveProductRequest req) {
        String sku = req.getSku() != null ? req.getSku().trim().toUpperCase() : "";
        if (sku.isEmpty()) throw new IllegalArgumentException("SKU is required");
        if (req.getNameEn() == null || req.getNameEn().trim().isEmpty() ||
            req.getNameKm() == null || req.getNameKm().trim().isEmpty()) {
            throw new IllegalArgumentException("Both English and Khmer names are required");
        }

        if (req.getId() == null || req.getId().isEmpty()) {
            if (productRepository.existsBySku(sku)) {
                throw new IllegalArgumentException("This SKU already exists");
            }
            Product p = new Product(uid(), sku, req.getNameEn().trim(), req.getNameKm().trim());
            return productRepository.save(p);
        } else {
            Product p = productRepository.findById(req.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (productRepository.existsBySkuAndIdNot(sku, req.getId())) {
                throw new IllegalArgumentException("This SKU already exists");
            }
            p.setSku(sku);
            p.setNameEn(req.getNameEn().trim());
            p.setNameKm(req.getNameKm().trim());
            return productRepository.save(p);
        }
    }

    @Transactional
    public void deleteProduct(String id) {
        if (blockRepository.existsByProductId(id) || slotMappingRepository.existsByProductId(id)) {
            throw new IllegalArgumentException("Product is assigned to a block or mapping. Remove it from blocks first.");
        }
        productRepository.deleteById(id);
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

        // Assign product to stock block as well
        stockB.setProductId(storeB.getProductId());
        blockRepository.save(stockB);

        SlotMapping mapping = new SlotMapping(uid(), code, storeBlockId, stockBlockId, storeB.getProductId());
        return slotMappingRepository.save(mapping);
    }

    @Transactional
    public void deleteMapping(String id) {
        slotMappingRepository.deleteById(id);
    }

    @Transactional
    public void resetAll() {
        slotMappingRepository.deleteAll();
        blockRepository.deleteAll();
        floorRepository.deleteAll();
        tableRepository.deleteAll();
        zoneRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Transactional
    public void seedDefaultData() {
        resetAll();

        List<Product> products = List.of(
                new Product(uid(), "COKE-330", "Coca-Cola Can 330ml", "កូកាកូឡា កំប៉ុង ៣៣០មីលីលីត្រ"),
                new Product(uid(), "WATER-500", "Drinking Water 500ml", "ទឹកសុទ្ធ ៥០០មីលីលីត្រ"),
                new Product(uid(), "NOODLE-01", "Instant Noodles Chicken", "មីកំប៉ុង រសជាតិមាន់"),
                new Product(uid(), "MILK-1L", "Fresh Milk 1L", "ទឹកដោះគោស្រស់ ១លីត្រ"),
                new Product(uid(), "RICE-5KG", "Jasmine Rice 5kg", "អង្ករម្លិះ ៥គីឡូក្រាម"),
                new Product(uid(), "SOAP-100", "Bath Soap 100g", "សាប៊ូងូតទឹក ១០០ក្រាម")
        );
        products = productRepository.saveAll(products);

        // Generate 3 zones, 2 tables, 5 floors, 3 blocks for STORE and STOCK_ROOM
        GenerateStructureRequest reqStore = new GenerateStructureRequest();
        reqStore.setArea("STORE");
        reqStore.setZones(3);
        reqStore.setTables(2);
        reqStore.setFloors(5);
        reqStore.setBlocks(3);
        generateStructure(reqStore);

        GenerateStructureRequest reqStock = new GenerateStructureRequest();
        reqStock.setArea("STOCK_ROOM");
        reqStock.setZones(3);
        reqStock.setTables(2);
        reqStock.setFloors(5);
        reqStock.setBlocks(3);
        generateStructure(reqStock);

        // Map first 6 store blocks to first 6 stock blocks with products
        List<Zone> storeZones = zoneRepository.findByAreaOrderByNumberAsc("STORE");
        List<Zone> stockZones = zoneRepository.findByAreaOrderByNumberAsc("STOCK_ROOM");

        if (!storeZones.isEmpty() && !stockZones.isEmpty()) {
            List<StoreTable> sTables = tableRepository.findByZoneIdOrderByNumberAsc(storeZones.get(0).getId());
            List<StoreTable> rTables = tableRepository.findByZoneIdOrderByNumberAsc(stockZones.get(0).getId());

            if (!sTables.isEmpty() && !rTables.isEmpty()) {
                List<Floor> sFloors = floorRepository.findByTableIdOrderByNumberAsc(sTables.get(0).getId());
                List<Floor> rFloors = floorRepository.findByTableIdOrderByNumberAsc(rTables.get(0).getId());

                if (!sFloors.isEmpty() && !rFloors.isEmpty()) {
                    List<Block> sBlocks = blockRepository.findByFloorIdOrderByNumberAsc(sFloors.get(0).getId());
                    List<Block> rBlocks = blockRepository.findByFloorIdOrderByNumberAsc(rFloors.get(0).getId());

                    int count = Math.min(Math.min(sBlocks.size(), rBlocks.size()), products.size());
                    for (int i = 0; i < count; i++) {
                        Block sb = sBlocks.get(i);
                        Block rb = rBlocks.get(i);
                        Product p = products.get(i);

                        sb.setProductId(p.getId());
                        blockRepository.save(sb);

                        createMapping(sb.getId(), rb.getId());
                    }
                }
            }
        }
    }
}
