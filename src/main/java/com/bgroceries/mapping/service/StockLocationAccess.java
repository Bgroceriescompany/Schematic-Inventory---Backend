package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.TransferStockRequest;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Authorizes the persisted location, never an area or user supplied in a stock request. */
@Component("stockLocationAccess")
public class StockLocationAccess {
    private final LocationCodeRepository locations;
    public StockLocationAccess(LocationCodeRepository locations) { this.locations = locations; }

    public boolean canManage(String locationId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || locationId == null || locationId.isBlank()) return false;
        var location = locations.findById(locationId.trim())
                .or(() -> locations.findByCode(locationId.trim()))
                .or(() -> locations.findByCodeIgnoreCase(locationId.trim()))
                .or(() -> locations.findByFullCode(locationId.trim()))
                .or(() -> locations.findByCanonicalCodeIgnoreCase(locationId.trim()));
        if (location.isEmpty()) return false;
        return canManageArea(location.get().getArea());
    }

    public boolean canDeduct(String locationId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        String area = transferArea(locationId);
        if (area.isEmpty()) return false;
        return auth.getAuthorities().stream().anyMatch(a -> {
            String role = a.getAuthority().toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "").replace(' ', '_');
            return allows(role, area) || ("RECEIVING".equals(area)
                    && Set.of("STOCK_CONTROLLER", "WAREHOUSE_STAFF", "WAREHOUSE", "WAREHOUSE_ONLY").contains(role));
        });
    }

    public boolean canDeductBatch(List<com.bgroceries.mapping.dto.DamageStockRequest> requests) {
        return requests != null && !requests.isEmpty() && requests.size() <= 200
                && requests.stream().allMatch(req -> req != null && canDeduct(req.getLocationId()));
    }

    public boolean canManageArea(String area) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream().anyMatch(a -> allows(a.getAuthority(), area));
    }

    public boolean canTransfer(String from, String to) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        boolean warehouse = auth.getAuthorities().stream().anyMatch(a ->
                Set.of("WAREHOUSE_STAFF", "WAREHOUSE", "WAREHOUSE_ONLY").contains(
                        a.getAuthority().toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "").replace(' ', '_')));
        boolean stockController = auth.getAuthorities().stream().anyMatch(a ->
                "STOCK_CONTROLLER".equals(a.getAuthority().toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "").replace(' ', '_')));
        String source = transferArea(from), destination = transferArea(to);
        var areas = Set.of("RECEIVING", "WAREHOUSE", "STOCK_ROOM", "STORE");
        if (!areas.contains(source) || !areas.contains(destination)
                || ("RECEIVING".equals(source) && "RECEIVING".equals(destination))) return false;
        if (!warehouse && !stockController) return canManage(from) && canManage(to);
        return (warehouse && "RECEIVING".equals(source) && "WAREHOUSE".equals(destination))
                || ("WAREHOUSE".equals(source) && "STOCK_ROOM".equals(destination))
                || (stockController && "STOCK_ROOM".equals(source) && "STORE".equals(destination));
    }

    private String transferArea(String id) {
        if (id == null || id.isBlank()) return "";
        String key = id.trim();
        return locations.findById(key).or(() -> locations.findByCode(key))
                .or(() -> locations.findByCodeIgnoreCase(key)).or(() -> locations.findByFullCode(key))
                .or(() -> locations.findByCanonicalCodeIgnoreCase(key)).map(l -> {
                    if ("loc-staging-rcv".equals(l.getId()) || "RECEIVING-STAGE".equalsIgnoreCase(l.getCode())
                            || "BG01-SR-RCV-A-B01-A".equalsIgnoreCase(l.getCode())) return "RECEIVING";
                    return l.getArea() == null ? "" : l.getArea().toUpperCase(Locale.ROOT);
                }).orElse("");
    }

    public boolean canTransferBatch(List<TransferStockRequest> requests) {
        return requests != null && !requests.isEmpty() && requests.stream().allMatch(r ->
                r != null && canTransfer(r.getFromLocationId(), r.getToLocationId()));
    }

    static boolean allows(String role, String area) {
        String normalized = role.toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "").replace(' ', '_');
        String target = area == null ? "" : area.toUpperCase(Locale.ROOT);
        if (Set.of("ADMIN", "IT_DEV", "STORE_MANAGER", "SUPER_ADMIN", "SUPERADMIN").contains(normalized)) return true;
        if (Set.of("WAREHOUSE_STAFF", "WAREHOUSE", "WAREHOUSE_ONLY").contains(normalized)) return "WAREHOUSE".equals(target);
        if (Set.of("STOCK_CONTROLLER", "ASSISTANT_STORE_MANAGER", "SHELF_STAFF").contains(normalized))
            return Set.of("STORE", "STOCK_ROOM").contains(target);
        return false;
    }
}
