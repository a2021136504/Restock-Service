package com.restockservice.dto;

public record RestockRequest(String skuCode, Integer quantity) {
}