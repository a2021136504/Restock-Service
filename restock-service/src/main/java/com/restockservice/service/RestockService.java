package com.restockservice.service;

import com.restockservice.client.InventoryClient;
import com.restockservice.dto.RestockRequest;
import com.restockservice.dto.RestockResponse;
import com.restockservice.exception.BusinessException;
import com.restockservice.model.Restock;
import com.restockservice.repository.RestockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Business logic lives here; the controller only translates HTTP. */
@Service
public class RestockService {

    private static final Logger log = LoggerFactory.getLogger(RestockService.class);

    private final RestockRepository restockRepository;
    private final InventoryClient inventoryClient;

    public RestockService(RestockRepository restockRepository, InventoryClient inventoryClient) {
        this.restockRepository = restockRepository;
        this.inventoryClient = inventoryClient;
    }

    public RestockResponse createRestock(RestockRequest request) {
        if (request.skuCode() == null || request.skuCode().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "skuCode is required");
        }

        // If inventory refuses or fails, this throws and nothing below runs:
        // a restock is only recorded once inventory has confirmed it.
        int newStockLevel = inventoryClient.restock(request.skuCode(), request.quantity());

        Restock restock = new Restock(UUID.randomUUID().toString(), request.skuCode(),
                request.quantity(), Instant.now(), newStockLevel);
        restockRepository.save(restock);
        log.info("Restock {} recorded: {} +{} (stock now {})",
                restock.id(), restock.skuCode(), restock.quantity(), newStockLevel);
        return toResponse(restock);
    }

    public List<RestockResponse> getAllRestocks() {
        return restockRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Optional<RestockResponse> getRestock(String id) {
        return restockRepository.findById(id).map(this::toResponse);
    }

    private RestockResponse toResponse(Restock r) {
        return new RestockResponse(r.id(), r.skuCode(), r.quantity(), r.createdAt(), r.newStockLevel());
    }
}