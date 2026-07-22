package com.stockflow.inventory_service.service;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockflow.inventory_service.client.ProductDetailsResponse;
import com.stockflow.inventory_service.client.ProductServiceClient;
import com.stockflow.inventory_service.dto.CreateInventoryRequest;
import com.stockflow.inventory_service.dto.InventoryResponse;
import com.stockflow.inventory_service.dto.QuantityUpdateRequest;
import com.stockflow.inventory_service.dto.StockMovementRequest;
import com.stockflow.inventory_service.dto.StockMovementResponse;
import com.stockflow.inventory_service.entity.InventoryItem;
import com.stockflow.inventory_service.entity.MovementType;
import com.stockflow.inventory_service.entity.StockMovement;
import com.stockflow.inventory_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.inventory_service.messaging.event.ReceivedOrderItem;
import com.stockflow.inventory_service.messaging.event.StockLowEvent;
import com.stockflow.inventory_service.messaging.event.StockUpdatedEvent;
import com.stockflow.inventory_service.messaging.producer.InventoryEventProducer;
import com.stockflow.inventory_service.repository.InventoryItemRepository;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final ProductServiceClient productServiceClient;
    private final InventoryEventProducer eventProducer;
    private final int reorderQuantity;

    public InventoryService(
            InventoryItemRepository inventoryItemRepository,
            ProductServiceClient productServiceClient,
            InventoryEventProducer eventProducer,
            @Value("${stockflow.reorder-quantity:50}") int reorderQuantity) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.productServiceClient = productServiceClient;
        this.eventProducer = eventProducer;
        this.reorderQuantity = reorderQuantity;
    }

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {
        validateCreateRequest(request);

        if (inventoryItemRepository.existsByProductId(request.getProductId())) {
            throw new InventoryValidationException(
                    "An inventory record already exists for product " + request.getProductId());
        }

        ProductDetailsResponse product = productServiceClient.getProduct(request.getProductId());
        InventoryItem item = new InventoryItem(request.getProductId(), request.getQuantity());
        InventoryItem savedItem = inventoryItemRepository.save(item);
        if (savedItem.getQuantity() != 0) {
            publishStockUpdated(savedItem.getProductId(), 0, savedItem.getQuantity(), "Initial stock");
        }
        publishLowStockIfNeeded(savedItem, product, product.getReorderLevel());
        return toResponse(savedItem, product.getReorderLevel());
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryItemRepository.findAll()
                .stream()
                .map(this::toResponseWithCurrentReorderLevel)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {
        return toResponseWithCurrentReorderLevel(findInventoryOrThrow(id));
    }

    @Transactional
    public InventoryResponse updateQuantity(Long id, QuantityUpdateRequest request) {
        if (request == null || request.getQuantity() == null) {
            throw new InventoryValidationException("Quantity is required");
        }

        InventoryItem item = findInventoryOrThrow(id);
        ProductDetailsResponse product = productServiceClient.getProduct(item.getProductId());
        int previousQuantity = item.getQuantity();
        item.adjustQuantity(request.getQuantity(), request.getReason());
        InventoryItem savedItem = inventoryItemRepository.save(item);
        if (previousQuantity != savedItem.getQuantity()) {
            publishStockUpdated(
                    savedItem.getProductId(),
                    previousQuantity,
                    savedItem.getQuantity(),
                    normaliseReason(request.getReason(), "Manual stock adjustment"));
            publishLowStockIfCrossed(savedItem, product, previousQuantity);
        }
        return toResponse(savedItem, product.getReorderLevel());
    }

    @Transactional
    public InventoryResponse recordMovement(Long id, StockMovementRequest request) {
        validateMovementRequest(request);

        InventoryItem item = findInventoryOrThrow(id);
        MovementType movementType = parseMovementType(request.getType());
        ProductDetailsResponse product = productServiceClient.getProduct(item.getProductId());
        int previousQuantity = item.getQuantity();

        if (movementType == MovementType.IN) {
            item.addStock(request.getQuantity(), request.getReason());
        } else {
            item.removeStock(request.getQuantity(), request.getReason());
        }

        InventoryItem savedItem = inventoryItemRepository.save(item);
        publishStockUpdated(
                savedItem.getProductId(),
                previousQuantity,
                savedItem.getQuantity(),
                normaliseReason(request.getReason(), movementType == MovementType.IN ? "Stock added" : "Stock removed"));
        publishLowStockIfCrossed(savedItem, product, previousQuantity);
        return toResponse(savedItem, product.getReorderLevel());
    }

    @Transactional
    public void receivePurchaseOrder(PurchaseOrderReceivedEvent event) {
        if (event.getPurchaseOrderId() == null || event.getItems() == null || event.getItems().isEmpty()) {
            throw new InventoryValidationException("Received purchase-order event is incomplete");
        }

        for (ReceivedOrderItem receivedItem : event.getItems()) {
            if (receivedItem.getProductId() == null || receivedItem.getReceivedQuantity() <= 0) {
                throw new InventoryValidationException("Received purchase-order item is invalid");
            }

            InventoryItem item = inventoryItemRepository.findByProductId(receivedItem.getProductId())
                    .orElseThrow(() -> new InventoryValidationException(
                            "No inventory record exists for product " + receivedItem.getProductId()));
            int previousQuantity = item.getQuantity();
            String reason = "Purchase order " + event.getPurchaseOrderId() + " received";
            item.addStock(receivedItem.getReceivedQuantity(), reason);
            InventoryItem savedItem = inventoryItemRepository.save(item);
            publishStockUpdated(
                    savedItem.getProductId(),
                    previousQuantity,
                    savedItem.getQuantity(),
                    "PURCHASE_ORDER_RECEIVED");
        }
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getMovements(Long id) {
        return findInventoryOrThrow(id).getMovements()
                .stream()
                .map(this::toMovementResponse)
                .toList();
    }

    private InventoryItem findInventoryOrThrow(Long id) {
        return inventoryItemRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));
    }

    private void validateCreateRequest(CreateInventoryRequest request) {
        if (request == null || request.getProductId() == null) {
            throw new InventoryValidationException("Product ID is required");
        }
        if (request.getQuantity() == null) {
            throw new InventoryValidationException("Initial quantity is required");
        }
    }

    private void validateMovementRequest(StockMovementRequest request) {
        if (request == null || request.getType() == null || request.getType().isBlank()) {
            throw new InventoryValidationException("Movement type must be IN or OUT");
        }
        if (request.getQuantity() == null) {
            throw new InventoryValidationException("Movement quantity is required");
        }
    }

    private MovementType parseMovementType(String type) {
        try {
            MovementType movementType = MovementType.valueOf(type.trim().toUpperCase(Locale.ROOT));
            if (movementType == MovementType.ADJUSTMENT) {
                throw new InventoryValidationException("Use the quantity endpoint for adjustments");
            }
            return movementType;
        } catch (IllegalArgumentException exception) {
            throw new InventoryValidationException("Movement type must be IN or OUT");
        }
    }

    private InventoryResponse toResponseWithCurrentReorderLevel(InventoryItem item) {
        int reorderLevel = productServiceClient.getReorderLevel(item.getProductId());
        return toResponse(item, reorderLevel);
    }

    private InventoryResponse toResponse(InventoryItem item, int reorderLevel) {
        boolean lowStock = item.getQuantity() < reorderLevel;
        return new InventoryResponse(
                item.getId(),
                item.getProductId(),
                item.getQuantity(),
                reorderLevel,
                lowStock);
    }

    private void publishLowStockIfCrossed(
            InventoryItem item,
            ProductDetailsResponse product,
            int previousQuantity) {
        if (previousQuantity >= product.getReorderLevel()
                && item.getQuantity() < product.getReorderLevel()) {
            publishLowStockIfNeeded(item, product, product.getReorderLevel());
        }
    }

    private void publishLowStockIfNeeded(
            InventoryItem item,
            ProductDetailsResponse product,
            int reorderLevel) {
        if (item.getQuantity() < reorderLevel) {
            eventProducer.publishStockLow(new StockLowEvent(
                    item.getProductId(),
                    product.getName(),
                    item.getQuantity(),
                    reorderLevel,
                    reorderQuantity));
        }
    }

    private void publishStockUpdated(
            Long productId,
            int previousQuantity,
            int newQuantity,
            String reason) {
        eventProducer.publishStockUpdated(new StockUpdatedEvent(
                productId,
                previousQuantity,
                newQuantity,
                reason));
    }

    private String normaliseReason(String reason, String defaultReason) {
        return reason == null || reason.isBlank() ? defaultReason : reason.trim();
    }

    private StockMovementResponse toMovementResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getOccurredAt());
    }
}
