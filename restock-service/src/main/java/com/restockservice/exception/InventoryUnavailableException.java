package com.restockservice.exception;

/** Inventory could not be reached, timed out or failed: an infrastructure failure
 *  (unlike BusinessException). This is what the circuit breaker counts. */
public class InventoryUnavailableException extends RuntimeException {

    public InventoryUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}