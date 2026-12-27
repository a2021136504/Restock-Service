package com.restockservice.client;

import com.restockservice.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class InventoryClient {

    private final WebClient webClient;

    public InventoryClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /** Asks inventory to add stock; returns the new quantity. */
    public int restock(String skuCode, Integer quantity) {
        InventoryRestockResponse response = webClient.post()
                .uri("http://inventory-service/api/inventory/{sku}/restocks", skuCode)
                .bodyValue(new InventoryRestockRequest(quantity))
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        r -> Mono.error(new BusinessException(HttpStatus.NOT_FOUND, "Unknown SKU: " + skuCode)))
                .onStatus(status -> status.value() == 400,
                        r -> Mono.error(new BusinessException(HttpStatus.BAD_REQUEST, "Invalid quantity: " + quantity)))
                .bodyToMono(InventoryRestockResponse.class)
                .block();
        return response.newQuantity();
    }

    public record InventoryRestockRequest(Integer quantity) {
    }

    public record InventoryRestockResponse(String skuCode, int newQuantity) {
    }
}