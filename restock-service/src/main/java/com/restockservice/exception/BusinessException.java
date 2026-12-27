package com.restockservice.exception;

import org.springframework.http.HttpStatus;

/** A business error (unknown SKU, invalid quantity): passed on to the client as is. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}