package com.restockservice.controller;

import com.restockservice.dto.RestockRequest;
import com.restockservice.dto.RestockResponse;
import com.restockservice.service.RestockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * The path prefix must match the gateway route predicate
 * (Path=/api/restocks/** in api-gateway's application.properties).
 */
@RestController
@RequestMapping("/api/restocks")
public class RestockController {

    private final RestockService restockService;

    public RestockController(RestockService restockService) {
        this.restockService = restockService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestockResponse createRestock(@RequestBody RestockRequest request) {
        return restockService.createRestock(request);
    }

    @GetMapping
    public List<RestockResponse> getAllRestocks() {
        return restockService.getAllRestocks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestockResponse> getRestock(@PathVariable String id) {
        return ResponseEntity.of(restockService.getRestock(id));
    }
}
