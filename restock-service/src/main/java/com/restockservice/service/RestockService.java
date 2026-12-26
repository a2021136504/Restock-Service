package com.restockservice.service;

import com.restockservice.dto.RestockRequest;
import com.restockservice.dto.RestockResponse;
import com.restockservice.model.Restock;
import com.restockservice.repository.RestockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Business logic lives here; the controller only translates HTTP. */
@Service
public class RestockService {

    private static final Logger log = LoggerFactory.getLogger(RestockService.class);

    private final RestockRepository restockRepository;

    public RestockService(RestockRepository restockRepository) {
        this.restockRepository = restockRepository;
    }

    public RestockResponse createRestock(RestockRequest request) {
        Restock restock = new Restock(UUID.randomUUID().toString(), request.name(), request.email());
        restockRepository.save(restock);
        log.info("Restock created with id {}", restock.id());
        return toResponse(restock);
    }

    public List<RestockResponse> getAllRestocks() {
        return restockRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Optional<RestockResponse> getRestock(String id) {
        return restockRepository.findById(id).map(this::toResponse);
    }

    private RestockResponse toResponse(Restock restock) {
        return new RestockResponse(restock.id(), restock.name(), restock.email());
    }
}
