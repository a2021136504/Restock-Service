package com.restockservice.dto;

import java.time.Instant;

public record RestockResponse(String id, String skuCode, int quantity, Instant createdAt, int newStockLevel) {
}