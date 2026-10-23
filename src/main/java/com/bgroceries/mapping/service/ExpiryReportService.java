package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.ExpiryReportItemDto;
import com.bgroceries.mapping.entity.LocationCode;
import com.bgroceries.mapping.entity.Product;
import com.bgroceries.mapping.entity.StockOnHand;
import com.bgroceries.mapping.repository.StockOnHandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpiryReportService {

    private final StockOnHandRepository stockOnHandRepository;

    public ExpiryReportService(StockOnHandRepository stockOnHandRepository) {
        this.stockOnHandRepository = stockOnHandRepository;
    }

    /**
     * Generate expiry report for items with remaining days <= daysLimit (7, 14, 30 days).
     */
    @Transactional(readOnly = true)
    public List<ExpiryReportItemDto> getExpiryReport(Integer daysLimit) {
        int maxDays = (daysLimit != null && daysLimit > 0) ? daysLimit : 30;
        LocalDate today = LocalDate.now();

        List<StockOnHand> allStocks = stockOnHandRepository.findAll();
        List<ExpiryReportItemDto> results = new ArrayList<>();

        for (StockOnHand stock : allStocks) {
            if (stock.getQty() == null || stock.getQty() <= 0) continue;
            if (stock.getExpiryDate() == null || stock.getExpiryDate().trim().isEmpty()) continue;

            LocalDate expiry = parseExpiryDate(stock.getExpiryDate().trim());
            if (expiry == null) continue;

            long daysRemaining = ChronoUnit.DAYS.between(today, expiry);

            // Include if expiring within threshold or already expired
            if (daysRemaining <= maxDays) {
                ExpiryReportItemDto item = new ExpiryReportItemDto();
                Product p = stock.getProduct();
                LocationCode loc = stock.getLocation();

                if (p != null) {
                    item.setProductId(p.getId());
                    item.setProductName(p.getNameEn());
                    item.setSku(p.getSku());
                    item.setTemperatureClass(p.getTemperatureClass());
                }
                if (loc != null) {
                    item.setLocationId(loc.getId());
                    item.setLocationCode(loc.getCode());
                    item.setCanonicalCode(loc.getCanonicalCode());
                    item.setStaffGuideName(loc.getStaffGuideName());
                    item.setZone(loc.getZone());
                    item.setArea(loc.getArea());
                    if (item.getTemperatureClass() == null) {
                        item.setTemperatureClass(loc.getTemperatureClass());
                    }
                }
                item.setBatchNo(stock.getBatchNo());
                item.setExpiryDate(stock.getExpiryDate());
                item.setDaysRemaining(daysRemaining);
                item.setQty(stock.getQty());

                if (daysRemaining < 0) {
                    item.setStatus("EXPIRED");
                } else if (daysRemaining <= 7) {
                    item.setStatus("CRITICAL");
                } else if (daysRemaining <= 14) {
                    item.setStatus("WARNING");
                } else {
                    item.setStatus("UPCOMING");
                }

                results.add(item);
            }
        }

        // Sort by days remaining ascending (most urgent first)
        results.sort(Comparator.comparingLong(ExpiryReportItemDto::getDaysRemaining)
                .thenComparing(ExpiryReportItemDto::getProductName, Comparator.nullsLast(String::compareTo)));

        return results;
    }

    private LocalDate parseExpiryDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            } catch (Exception e2) {
                try {
                    return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                } catch (Exception e3) {
                    return null;
                }
            }
        }
    }
}
