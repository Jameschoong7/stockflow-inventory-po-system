package com.stockflow.inventory_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockflow.inventory_service.entity.InventoryItem;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    boolean existsByProductId(Long productId);
}
