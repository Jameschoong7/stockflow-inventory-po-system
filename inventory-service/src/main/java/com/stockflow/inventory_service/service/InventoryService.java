package com.stockflow.inventory_service.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockflow.inventory_service.client.ProductServiceClient;
import com.stockflow.inventory_service.dto.CreateInventoryRequest;
import com.stockflow.inventory_service.dto.InventoryResponse;
import com.stockflow.inventory_service.dto.QuantityUpdateRequest;
import com.stockflow.inventory_service.dto.StockMovementRequest;
import com.stockflow.inventory_service.dto.StockMovementResponse;
import com.stockflow.inventory_service.entity.InventoryItem;
import com.stockflow.inventory_service.entity.MovementType;
import com.stockflow.inventory_service.entity.StockMovement;
import com.stockflow.inventory_service.repository.InventoryItemRepository;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final ProductServiceClient productServiceClient;

    public InventoryService(
            InventoryItemRepository inventoryItemRepository,
            ProductServiceClient productServiceClient) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {
        validateCreateRequest(request);

        if (inventoryItemRepository.existsByProductId(request.getProductId())) {
            throw new InventoryValidationException(
                    "An inventory record already exists for product " + request.getProductId());
        }

        int reorderLevel = productServiceClient.getReorderLevel(request.getProductId());
        InventoryItem item = new InventoryItem(request.getProductId(), request.getQuantity());
        InventoryItem savedItem = inventoryItemRepository.save(item);
        return toResponse(savedItem, reorderLevel);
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
        int reorderLevel = productServiceClient.getReorderLevel(item.getProductId());
        item.adjustQuantity(request.getQuantity(), request.getReason());
        return toResponse(inventoryItemRepository.save(item), reorderLevel);
    }

    @Transactional
    public InventoryResponse recordMovement(Long id, StockMovementRequest request) {
        validateMovementRequest(request);

        InventoryItem item = findInventoryOrThrow(id);
        MovementType movementType = parseMovementType(request.getType());
        int reorderLevel = productServiceClient.getReorderLevel(item.getProductId());

        if (movementType == MovementType.IN) {
            item.addStock(request.getQuantity(), request.getReason());
        } else {
            item.removeStock(request.getQuantity(), request.getReason());
        }

        return toResponse(inventoryItemRepository.save(item), reorderLevel);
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

    private StockMovementResponse toMovementResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getOccurredAt());
    }
}
