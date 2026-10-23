package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.ExpiryReportItemDto;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExpiryReportServiceTest {

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @InjectMocks
    private ExpiryReportService expiryReportService;

    private Product prodA;
    private Product prodB;
    private LocationCode loc;

    @BeforeEach
    void setUp() {
        prodA = new Product();
        prodA.setId("p1");
        prodA.setSku("YOG-01");
        prodA.setNameEn("Greek Yogurt");
        prodA.setTemperatureClass("CHILLED");

        prodB = new Product();
        prodB.setId("p2");
        prodB.setSku("APPLE-01");
        prodB.setNameEn("Fuji Apples");
        prodB.setTemperatureClass("CHILLED");

        loc = LocationCode.create();
        loc.setId("loc-1");
        loc.setCode("CHILL-01-A");
        loc.setArea("STORE");
    }

    @Test
    void testExpiryReportFiltersCorrectlyByThresholds() {
        LocalDate today = LocalDate.now();

        // Expired 2 days ago
        StockOnHand sExpired = new StockOnHand();
        sExpired.setProduct(prodA);
        sExpired.setLocation(loc);
        sExpired.setQty(5);
        sExpired.setBatchNo("B-EXP");
        sExpired.setExpiryDate(today.minusDays(2).toString());

        // Expiring in 4 days (CRITICAL <= 7)
        StockOnHand sCritical = new StockOnHand();
        sCritical.setProduct(prodA);
        sCritical.setLocation(loc);
        sCritical.setQty(10);
        sCritical.setBatchNo("B-CRIT");
        sCritical.setExpiryDate(today.plusDays(4).toString());

        // Expiring in 10 days (WARNING <= 14)
        StockOnHand sWarning = new StockOnHand();
        sWarning.setProduct(prodB);
        sWarning.setLocation(loc);
        sWarning.setQty(15);
        sWarning.setBatchNo("B-WARN");
        sWarning.setExpiryDate(today.plusDays(10).toString());

        // Expiring in 25 days (UPCOMING <= 30)
        StockOnHand sUpcoming = new StockOnHand();
        sUpcoming.setProduct(prodB);
        sUpcoming.setLocation(loc);
        sUpcoming.setQty(20);
        sUpcoming.setBatchNo("B-UP");
        sUpcoming.setExpiryDate(today.plusDays(25).toString());

        // Expiring in 60 days (Should be excluded for days=30)
        StockOnHand sFar = new StockOnHand();
        sFar.setProduct(prodB);
        sFar.setLocation(loc);
        sFar.setQty(30);
        sFar.setBatchNo("B-FAR");
        sFar.setExpiryDate(today.plusDays(60).toString());

        when(stockOnHandRepository.findAll())
                .thenReturn(Arrays.asList(sUpcoming, sFar, sExpired, sCritical, sWarning));

        // Test <= 7 days limit: only expired and critical
        List<ExpiryReportItemDto> report7 = expiryReportService.getExpiryReport(7);
        assertEquals(2, report7.size());
        assertEquals("EXPIRED", report7.get(0).getStatus());
        assertEquals("CRITICAL", report7.get(1).getStatus());

        // Test <= 30 days limit: expired, critical, warning, upcoming (excludes 60d)
        List<ExpiryReportItemDto> report30 = expiryReportService.getExpiryReport(30);
        assertEquals(4, report30.size());
        // Verify sorted by daysRemaining ascending
        assertTrue(report30.get(0).getDaysRemaining() < report30.get(1).getDaysRemaining());
        assertTrue(report30.get(1).getDaysRemaining() < report30.get(2).getDaysRemaining());
        assertTrue(report30.get(2).getDaysRemaining() < report30.get(3).getDaysRemaining());
    }
}
