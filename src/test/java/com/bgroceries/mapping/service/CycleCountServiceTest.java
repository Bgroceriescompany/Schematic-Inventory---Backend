package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CycleCountServiceTest {

    @Mock
    private CountSessionRepository countSessionRepository;

    @Mock
    private CountLineRepository countLineRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PlanogramAssignmentRepository planogramAssignmentRepository;

    @InjectMocks
    private CycleCountService cycleCountService;

    private LocationCode loc;
    private Product prod;

    @BeforeEach
    void setUp() {
        loc = LocationCode.create();
        loc.setId("loc-1");
        loc.setCode("GRC-01-A");
        loc.setZone("GRC");

        prod = new Product();
        prod.setId("prod-1");
        prod.setSku("COKE-330");
        prod.setNameEn("Coca Cola 330ml");
    }

    @Test
    void testRecordCountsAndManagerApprovalCreatesAdjustMovements() {
        CountSession session = new CountSession();
        session.setId("cs-test-1");
        session.setSessionNo("CC-20261015-001");
        session.setStatus("COUNTING");

        CountLine line = new CountLine();
        line.setId("cl-1");
        line.setSessionId("cs-test-1");
        line.setLocation(loc);
        line.setProduct(prod);
        line.setSystemQty(10);
        line.setBatchNo("B123");

        when(countSessionRepository.findById("cs-test-1")).thenReturn(Optional.of(session));
        when(countLineRepository.findBySessionId("cs-test-1")).thenReturn(Collections.singletonList(line));
        when(countLineRepository.findBySessionIdWithLocationAndProduct("cs-test-1")).thenReturn(Collections.singletonList(line));

        RecordCountRequest recReq = new RecordCountRequest();
        recReq.setCounts(Collections.singletonMap("cl-1", 12));

        cycleCountService.recordCounts("cs-test-1", recReq);

        assertEquals(12, line.getCountedQty());
        assertEquals(2, line.getVarianceQty());
        assertEquals("DISCREPANCY", line.getStatus());

        StockOnHand existingSoh = new StockOnHand();
        existingSoh.setProduct(prod);
        existingSoh.setLocation(loc);
        existingSoh.setBatchNo("B123");
        existingSoh.setQty(10);

        when(stockOnHandRepository.findForUpdateByProductAndLocationAndBatch("prod-1", "loc-1", "B123"))
                .thenReturn(Optional.of(existingSoh));

        CycleCountSessionDto approvedDto = cycleCountService.approveSession("cs-test-1", "Manager Dave", "Variance verified");

        assertEquals("APPROVED", approvedDto.getStatus());
        assertEquals("Manager Dave", approvedDto.getApprovedBy());

        verify(stockMovementRepository).save(argThat(m ->
                "ADJUST".equals(m.getType()) &&
                m.getQty() == 2 &&
                m.getToLocation() != null &&
                m.getRefDoc().equals("CC-20261015-001")
        ));

        assertEquals(12, existingSoh.getQty());
    }

    @Test
    void testRecordCountsRejectsNegativeCountedQuantity() {
        CountSession session = new CountSession();
        session.setId("cs-neg");
        session.setStatus("COUNTING");

        CountLine line = new CountLine();
        line.setId("cl-neg");
        line.setSessionId("cs-neg");
        line.setLocation(loc);
        line.setProduct(prod);
        line.setSystemQty(5);

        when(countSessionRepository.findById("cs-neg")).thenReturn(Optional.of(session));
        when(countLineRepository.findBySessionId("cs-neg")).thenReturn(Collections.singletonList(line));

        RecordCountRequest recReq = new RecordCountRequest();
        recReq.setCounts(Collections.singletonMap("cl-neg", -3)); // Negative input!

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                cycleCountService.recordCounts("cs-neg", recReq));
        assertTrue(ex.getMessage().contains("cannot be negative"));
    }

    @Test
    void testCannotModifyAlreadyApprovedSession() {
        CountSession session = new CountSession();
        session.setId("cs-approved");
        session.setStatus("APPROVED");

        when(countSessionRepository.findById("cs-approved")).thenReturn(Optional.of(session));

        RecordCountRequest recReq = new RecordCountRequest();
        recReq.setCounts(Collections.singletonMap("cl-1", 10));

        assertThrows(IllegalStateException.class, () ->
                cycleCountService.recordCounts("cs-approved", recReq));

        assertThrows(IllegalStateException.class, () ->
                cycleCountService.startCounting("cs-approved"));

        assertThrows(IllegalStateException.class, () ->
                cycleCountService.submitForReview("cs-approved"));

        assertThrows(IllegalStateException.class, () ->
                cycleCountService.approveSession("cs-approved", "Mgr", ""));

        assertThrows(IllegalStateException.class, () ->
                cycleCountService.deleteSession("cs-approved"));
    }
}
