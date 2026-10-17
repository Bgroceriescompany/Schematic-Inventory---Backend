package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.SaveProductRequest;
import com.bgroceries.mapping.dto.ReceiveStagingRequest;
import com.bgroceries.mapping.entity.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductStockImportService {
    private final MappingService mapping;
    private final ReceivingPutAwayService receiving;

    public ProductStockImportService(MappingService mapping, ReceivingPutAwayService receiving) {
        this.mapping = mapping;
        this.receiving = receiving;
    }

    public record ImportRow(SaveProductRequest product, Integer qty, String reference, String expiryDate) {}

    @Transactional
    public Product importRow(ImportRow row) {
        if (row.product() == null || row.qty() == null || row.qty() < 0
                || row.reference() == null || row.reference().isBlank()) {
            throw new IllegalArgumentException("Product, non-negative whole quantity and import reference are required");
        }
        Product product = mapping.saveProduct(row.product());
        if (row.qty() > 0) {
            ReceiveStagingRequest receipt = new ReceiveStagingRequest();
            receipt.setProductId(product.getId());
            receipt.setQty(row.qty());
            receipt.setRefDoc(row.reference());
            receipt.setExpiryDate(row.expiryDate());
            receipt.setReason("Opening stock from Excel import");
            receiving.receiveIntoStaging(receipt);
        }
        return product;
    }
}
