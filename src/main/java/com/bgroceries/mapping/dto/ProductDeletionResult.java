package com.bgroceries.mapping.dto;

import java.util.List;

public record ProductDeletionResult(List<Item> deleted, List<Item> failed) {
    public record Item(String id, String sku, String name, String error) {}
    public int getDeletedCount() { return deleted.size(); }
    public int getFailedCount() { return failed.size(); }
}
