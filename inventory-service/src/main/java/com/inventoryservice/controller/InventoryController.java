package com.inventoryservice.controller;

import com.inventoryservice.dto.InventoryResponse;
import com.inventoryservice.dto.RestockRequest;
import com.inventoryservice.dto.RestockResponse;
import com.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // Test hook for the "slow inventory" scenario. 0 = no delay (default).
    @Value("${inventory.restock.delay-ms:0}")
    private long restockDelayMs;

    // eg: http://localhost:8082/api/inventory?skuCode=iphone_13&skuCode=iphone_14
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventoryResponse> isInStock(@RequestParam List<String> skuCode) {
        return inventoryService.isInStock(skuCode);
    }

    @PostMapping("/{skuCode}/restocks")
    @ResponseStatus(HttpStatus.CREATED)
    public RestockResponse restock(@PathVariable String skuCode,
                                   @RequestBody RestockRequest request) {
        RestockResponse response = inventoryService.restock(skuCode, request.quantity());
        simulateDelay();
        return response;
    }

    private void simulateDelay() {
        if (restockDelayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(restockDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}