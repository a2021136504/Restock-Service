package com.restockservice.repository;

import com.restockservice.model.Restock;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory storage: data is lost on restart and not shared between instances.
 * The method names match Spring Data's, so this class can later be replaced by
 * an interface such as {@code JpaRepository<Restock, String>} or
 * {@code MongoRepository<Restock, String>} without touching the service.
 */
@Repository
public class RestockRepository {

    private final Map<String, Restock> restocks = new ConcurrentHashMap<>();

    public Restock save(Restock restock) {
        restocks.put(restock.id(), restock);
        return restock;
    }

    public List<Restock> findAll() {
        return restocks.values().stream()
                .sorted(Comparator.comparing(Restock::createdAt).reversed())
                .toList();
    }

    public Optional<Restock> findById(String id) {
        return Optional.ofNullable(restocks.get(id));
    }
}
