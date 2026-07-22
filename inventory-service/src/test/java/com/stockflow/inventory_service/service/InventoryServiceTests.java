package com.stockflow.inventory_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stockflow.inventory_service.client.ProductServiceClient;
import com.stockflow.inventory_service.client.ProductDetailsResponse;
import com.stockflow.inventory_service.dto.CreateInventoryRequest;
import com.stockflow.inventory_service.dto.InventoryResponse;
import com.stockflow.inventory_service.dto.StockMovementRequest;
import com.stockflow.inventory_service.entity.InventoryItem;
import com.stockflow.inventory_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.inventory_service.messaging.event.ReceivedOrderItem;
import com.stockflow.inventory_service.messaging.event.StockLowEvent;
import com.stockflow.inventory_service.messaging.producer.InventoryEventProducer;
import com.stockflow.inventory_service.repository.InventoryItemRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTests {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private InventoryEventProducer eventProducer;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(
                inventoryItemRepository,
                productServiceClient,
                eventProducer,
                50);
    }

    @Test
    void reportsNormalStockWhenQuantityIsAboveReorderLevel() {
        CreateInventoryRequest request = new CreateInventoryRequest();
        request.setProductId(1L);
        request.setQuantity(50);

        when(inventoryItemRepository.existsByProductId(1L)).thenReturn(false);
        when(productServiceClient.getProduct(1L)).thenReturn(product(1L, "A4 Paper", 20));
        when(inventoryItemRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response = inventoryService.createInventory(request);

        assertFalse(response.isLowStock());
        verify(eventProducer, never()).publishStockLow(any(StockLowEvent.class));
    }

    @Test
    void reportsLowStockAfterOutgoingMovement() {
        InventoryItem item = new InventoryItem(1L, 50);
        StockMovementRequest request = new StockMovementRequest();
        request.setType("OUT");
        request.setQuantity(35);
        request.setReason("Department usage");

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(productServiceClient.getProduct(1L)).thenReturn(product(1L, "A4 Paper", 20));
        when(inventoryItemRepository.save(item)).thenReturn(item);

        InventoryResponse response = inventoryService.recordMovement(1L, request);

        assertTrue(response.isLowStock());
        verify(eventProducer).publishStockLow(any(StockLowEvent.class));
    }

    @Test
    void addsReceivedPurchaseOrderQuantityToInventory() {
        InventoryItem item = new InventoryItem(1L, 15);
        ReceivedOrderItem receivedItem = new ReceivedOrderItem();
        receivedItem.setProductId(1L);
        receivedItem.setReceivedQuantity(50);
        PurchaseOrderReceivedEvent event = new PurchaseOrderReceivedEvent();
        event.setPurchaseOrderId(10L);
        event.setItems(java.util.List.of(receivedItem));

        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(item));
        when(inventoryItemRepository.save(item)).thenReturn(item);

        inventoryService.receivePurchaseOrder(event);

        assertEquals(65, item.getQuantity());
        verify(eventProducer).publishStockUpdated(any());
    }

    private ProductDetailsResponse product(Long id, String name, int reorderLevel) {
        ProductDetailsResponse product = new ProductDetailsResponse();
        product.setId(id);
        product.setName(name);
        product.setReorderLevel(reorderLevel);
        return product;
    }
}
