package com.inventoryservice.repository;

import com.inventoryservice.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findBySkuCodeIn(List<String> skuCode);

    // Used only by the restock write: locks the row so two concurrent restocks
    // of the same SKU cannot overwrite each other's update.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findBySkuCode(String skuCode);
}
