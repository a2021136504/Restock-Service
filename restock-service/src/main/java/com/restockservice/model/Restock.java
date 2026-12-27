package com.restockservice.model;

import java.time.Instant;

public record Restock(String id, String skuCode, int quantity,
                      Instant createdAt, int newStockLevel) {
}
