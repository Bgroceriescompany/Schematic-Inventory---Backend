package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.dto.ReceiveStagingRequest;
import com.bgroceries.mapping.dto.ReceiveStockRequest;
import com.bgroceries.mapping.repository.LocationCodeRepository;
import com.bgroceries.mapping.repository.ProductRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.security.access.prepost.PreAuthorize;
import com.bgroceries.mapping.entity.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductStockImportService {
    private final MappingService mapping;
    private final ReceivingPutAwayService receiving;
    private final StockMovementService movements;
    private final LocationCodeRepository locations;
    private final ProductRepository products;

    public ProductStockImportService(MappingService mapping, ReceivingPutAwayService receiving,
                                     StockMovementService movements, LocationCodeRepository locations, ProductRepository products) {
        this.mapping = mapping;
        this.receiving = receiving;
        this.movements = movements;
        this.locations = locations;
        this.products = products;
    }

    public record ImportRow(SaveProductRequest product, java.math.BigDecimal qty, String reference, String expiryDate) {
        int quantity() {
            if (product == null || qty == null || qty.signum() < 0 || reference == null || reference.isBlank()) {
                throw new IllegalArgumentException("Product, non-negative whole quantity and import reference are required");
            }
            try { return qty.intValueExact(); }
            catch (ArithmeticException e) { throw new IllegalArgumentException("Quantity must fit a whole stock unit"); }
        }
    }

    @Transactional
    @PreAuthorize("@stockLocationAccess.canManage(#p1)")
    public Product importMainStore(ImportRow row, String locationCode) {
        int qty = row.quantity();
        var location = locations.findByCodeIgnoreCase(locationCode)
                .filter(l -> l.isMainStore() && "ACTIVE".equalsIgnoreCase(l.getStatus()))
                .orElseThrow(() -> new IllegalArgumentException("Select an active Main Store location"));
        row.product().setMainStoreLocationCode(location.getCode());
        Product product = mapping.saveProduct(row.product());
        if (qty > 0) {
            var receipt = new ReceiveStockRequest();
            receipt.setProductId(product.getId());
            receipt.setLocationId(location.getId());
            receipt.setQty(qty);
            receipt.setExpiryDate(row.expiryDate());
            receipt.setRefDoc(row.reference());
            receipt.setReason("Opening stock from Excel import");
            movements.receive(receipt);
        }
        return product;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @PreAuthorize("@stockLocationAccess.canManage('MAIN-STORE')")
    public int confirmNewProducts(List<ImportRow> rows) {
        if (rows == null || rows.isEmpty()) throw new IllegalArgumentException("No new products to confirm");
        var skus = new HashSet<String>();
        var barcodes = new HashSet<String>();
        for (ImportRow row : rows) {
            if (row == null) throw new IllegalArgumentException("Empty product row");
            row.quantity();
            var product = row.product();
            if (product.getId() != null || product.getSku() == null || product.getNameEn() == null || product.getUnit() == null) {
                throw new IllegalArgumentException("Safe import requires a new SKU, name and unit of measure");
            }
            String sku = product.getSku().trim().toUpperCase(Locale.ROOT);
            if (!skus.add(sku) || products.existsBySku(sku)) {
                throw new IllegalArgumentException("SKU already exists. Refresh the comparison: " + sku);
            }
            String barcode = product.getBarcode();
            if (barcode != null && (!barcodes.add(barcode.toUpperCase(Locale.ROOT)) || products.existsByBarcodeIgnoreCase(barcode))) {
                throw new IllegalArgumentException("Barcode already exists. Refresh the comparison: " + barcode);
            }
        }
        for (ImportRow row : rows) importMainStore(row, "MAIN-STORE");
        return rows.size();
    }

    @Transactional
    public Product importRow(ImportRow row) {
        int qty = row.quantity();
        Product product = mapping.saveProduct(row.product());
        if (qty > 0) {
            ReceiveStagingRequest receipt = new ReceiveStagingRequest();
            receipt.setProductId(product.getId());
            receipt.setQty(qty);
            receipt.setRefDoc(row.reference());
            receipt.setExpiryDate(row.expiryDate());
            receipt.setReason("Opening stock from Excel import");
            receiving.receiveIntoStaging(receipt);
        }
        return product;
    }
}
