package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.CountLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CountLineRepository extends JpaRepository<CountLine, String> {

    List<CountLine> findBySessionId(String sessionId);

    @Query("SELECT cl FROM CountLine cl JOIN FETCH cl.location JOIN FETCH cl.product WHERE cl.sessionId = :sessionId ORDER BY cl.location.walkingSequence ASC, cl.location.code ASC")
    List<CountLine> findBySessionIdWithLocationAndProduct(@Param("sessionId") String sessionId);

    List<CountLine> findBySessionIdAndStatus(String sessionId, String status);
    long countBySessionId(String sessionId);
    long countBySessionIdAndCountedQtyIsNotNull(String sessionId);
    long countBySessionIdAndVarianceQtyNot(String sessionId, int variance);
    void deleteBySessionId(String sessionId);
}
