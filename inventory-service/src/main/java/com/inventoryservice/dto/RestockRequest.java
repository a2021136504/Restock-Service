package com.inventoryservice.dto;

/** Body of POST /api/inventory/{skuCode}/restocks. Integer so a missing field is null, not 0. */
public record RestockRequest(Integer quantity) {
}