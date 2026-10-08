package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.LocationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationCodeRepository extends JpaRepository<LocationCode, String> {

    Optional<LocationCode> findByCode(String code);

    Optional<LocationCode> findByFullCode(String fullCode);

    List<LocationCode> findByAreaOrderByCodeAsc(String area);

    List<LocationCode> findByZoneOrderByCodeAsc(String zone);

    List<LocationCode> findByAisleOrderByCodeAsc(String aisle);

    List<LocationCode> findByBarcode(String barcode);

    List<LocationCode> findByProductId(String productId);

    List<LocationCode> findByBlockId(String blockId);

    @Query("SELECT l FROM LocationCode l WHERE " +
           "LOWER(l.code) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.fullCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.categoryDesc) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.zoneName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(l.barcode) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<LocationCode> search(@Param("kw") String kw);
}
