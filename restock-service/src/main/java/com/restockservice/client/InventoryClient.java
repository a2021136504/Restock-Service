package com.restockservice.client;

import com.restockservice.exception.BusinessException;
import com.restockservice.exception.InventoryUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Exceptions;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class InventoryClient {

    private final WebClient webClient;
    private final Duration timeout;

    public InventoryClient(WebClient.Builder webClientBuilder,
                           @Value("${restock.inventory.timeout:2s}") Duration timeout) {
        this.webClient = webClientBuilder.build();
        this.timeout = timeout;
    }

    /**
     * Asks inventory to add stock; returns the new quantity.
     *
     * No retry on purpose: this is a write (POST) and is not idempotent. If inventory applied
     * the restock but the response was lost, a retry would add the stock twice.
     */
    @CircuitBreaker(name = "inventoryRestock", fallbackMethod = "restockFallback")
    public int restock(String skuCode, Integer quantity) {
        try {
            InventoryRestockResponse response = webClient.post()
                    .uri("http://inventory-service/api/inventory/{sku}/restocks", skuCode)
                    .bodyValue(new InventoryRestockRequest(quantity))
                    .retrieve()
                    .onStatus(status -> status.value() == 404,
                            r -> Mono.error(new BusinessException(HttpStatus.NOT_FOUND, "Unknown SKU: " + skuCode)))
                    .onStatus(status -> status.value() == 400,
                            r -> Mono.error(new BusinessException(HttpStatus.BAD_REQUEST, "Invalid quantity: " + quantity)))
                    .bodyToMono(InventoryRestockResponse.class)
                    .timeout(timeout)   // a slow call fails here, and the breaker counts it
                    .block();
            return response.newQuantity();
        } catch (BusinessException e) {
            throw e;   // business answer (404/400): passed on, not counted by the breaker
        } catch (RuntimeException e) {
            boolean timedOut = Exceptions.unwrap(e) instanceof TimeoutException;
            String reason = timedOut
                    ? "Inventory did not respond within " + timeout.toSeconds() + "s (timeout)."
                    : "Inventory is unavailable.";
            throw new InventoryUnavailableException(
                    reason + " The restock was not recorded; try again later.", e);
        }
    }

    /** Only for an OPEN circuit. Any other exception has no matching fallback and propagates as is. */
    public int restockFallback(String skuCode, Integer quantity, CallNotPermittedException e) {
        throw new InventoryUnavailableException(
                "Inventory is unavailable (circuit open). The restock was not recorded; try again later.", e);
    }

    public record InventoryRestockRequest(Integer quantity) {
    }

    public record InventoryRestockResponse(String skuCode, int newQuantity) {
    }
}