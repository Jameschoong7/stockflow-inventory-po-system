package com.stockflow.inventory_service.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stockflow.inventory_service.client.ProductServiceClient;
import com.stockflow.inventory_service.dto.CreateInventoryRequest;
import com.stockflow.inventory_service.dto.InventoryResponse;
import com.stockflow.inventory_service.dto.StockMovementRequest;
import com.stockflow.inventory_service.entity.InventoryItem;
import com.stockflow.inventory_service.repository.InventoryItemRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTests {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryItemRepository, productServiceClient);
    }

    @Test
    void reportsNormalStockWhenQuantityIsAboveReorderLevel() {
        CreateInventoryRequest request = new CreateInventoryRequest();
        request.setProductId(1L);
        request.setQuantity(50);

        when(inventoryItemRepository.existsByProductId(1L)).thenReturn(false);
        when(productServiceClient.getReorderLevel(1L)).thenReturn(20);
        when(inventoryItemRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response = inventoryService.createInventory(request);

        assertFalse(response.isLowStock());
    }

    @Test
    void reportsLowStockAfterOutgoingMovement() {
        InventoryItem item = new InventoryItem(1L, 50);
        StockMovementRequest request = new StockMovementRequest();
        request.setType("OUT");
        request.setQuantity(35);
        request.setReason("Department usage");

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(productServiceClient.getReorderLevel(1L)).thenReturn(20);
        when(inventoryItemRepository.save(item)).thenReturn(item);

        InventoryResponse response = inventoryService.recordMovement(1L, request);

        assertTrue(response.isLowStock());
    }
}
