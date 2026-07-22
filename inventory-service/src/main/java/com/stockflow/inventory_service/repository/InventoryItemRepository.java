package com.stockflow.inventory_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.stockflow.inventory_service.entity.InventoryItem;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    boolean existsByProductId(Long productId);

    Optional<InventoryItem> findByProductId(Long productId);
}
