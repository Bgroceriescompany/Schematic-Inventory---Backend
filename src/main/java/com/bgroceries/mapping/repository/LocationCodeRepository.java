package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.LocationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationCodeRepository extends JpaRepository<LocationCode, String>, LocationCodeWriter {

    @Override
    <S extends LocationCode> S save(S location);

    @Override
    <S extends LocationCode> List<S> saveAll(Iterable<S> locations);

    Optional<LocationCode> findByCode(String code);
    Optional<LocationCode> findByCodeIgnoreCase(String code);
    Optional<LocationCode> findByCanonicalCode(String canonicalCode);
    Optional<LocationCode> findByCanonicalCodeIgnoreCase(String canonicalCode);
    boolean existsByCanonicalCodeIgnoreCase(String canonicalCode);
    boolean existsByCodeIgnoreCase(String code);
    List<LocationCode> findByFixtureId(String fixtureId);

    Optional<LocationCode> findByFullCode(String fullCode);

    List<LocationCode> findByAreaOrderByCodeAsc(String area);

    List<LocationCode> findByZoneOrderByCodeAsc(String zone);

    List<LocationCode> findByAisleOrderByCodeAsc(String aisle);

    List<LocationCode> findByBarcode(String barcode);

    List<LocationCode> findByProductId(String productId);

    List<LocationCode> findByBlockId(String blockId);

    List<LocationCode> findByMainStoreLocationCode(String mainStoreLocationCode);

    List<LocationCode> findByStockRoomLocationCode(String stockRoomLocationCode);

    @Query("SELECT l FROM LocationCode l WHERE TYPE(l) = MainStoreLocationCode ORDER BY l.code ASC")
    List<LocationCode> findMainStoreLocations();

    @Query("SELECT l FROM LocationCode l WHERE TYPE(l) = StockRoomLocationCode ORDER BY l.code ASC")
    List<LocationCode> findStockRoomLocations();

    @Query("SELECT l FROM LocationCode l WHERE " +
           "LOWER(l.code) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.fullCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.categoryDesc) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.zoneName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "(:kw IS NOT NULL AND l.mainStoreLocationCode IS NOT NULL AND LOWER(l.mainStoreLocationCode) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "(:kw IS NOT NULL AND l.stockRoomLocationCode IS NOT NULL AND LOWER(l.stockRoomLocationCode) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "(:kw IS NOT NULL AND l.linkedStoreLocation IS NOT NULL AND LOWER(l.linkedStoreLocation) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "(:kw IS NOT NULL AND l.linkedStockRoom IS NOT NULL AND LOWER(l.linkedStockRoom) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "LOWER(l.barcode) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<LocationCode> search(@Param("kw") String kw);

    @Query("SELECT l FROM LocationCode l WHERE TYPE(l) = MainStoreLocationCode AND (" +
           "LOWER(l.code) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.fullCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.categoryDesc) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.zoneName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "(:kw IS NOT NULL AND l.stockRoomLocationCode IS NOT NULL AND LOWER(l.stockRoomLocationCode) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "(:kw IS NOT NULL AND l.linkedStockRoom IS NOT NULL AND LOWER(l.linkedStockRoom) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "LOWER(l.barcode) LIKE LOWER(CONCAT('%', :kw, '%'))) ORDER BY l.code ASC")
    List<LocationCode> searchMainStoreLocations(@Param("kw") String kw);

    @Query("SELECT l FROM LocationCode l WHERE TYPE(l) = StockRoomLocationCode AND (" +
           "LOWER(l.code) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.fullCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.categoryDesc) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.zoneName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "(:kw IS NOT NULL AND l.mainStoreLocationCode IS NOT NULL AND LOWER(l.mainStoreLocationCode) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "(:kw IS NOT NULL AND l.linkedStoreLocation IS NOT NULL AND LOWER(l.linkedStoreLocation) LIKE LOWER(CONCAT('%', :kw, '%'))) OR " +
           "LOWER(l.barcode) LIKE LOWER(CONCAT('%', :kw, '%'))) ORDER BY l.code ASC")
    List<LocationCode> searchStockRoomLocations(@Param("kw") String kw);
}
