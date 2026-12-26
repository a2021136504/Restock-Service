package com.inventoryservice.dto;

/** The quantity in stock after the restock was applied. */
public record RestockResponse(String skuCode, int newQuantity) {
}