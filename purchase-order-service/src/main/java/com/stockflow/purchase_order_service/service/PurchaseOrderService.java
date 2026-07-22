package com.stockflow.purchase_order_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockflow.purchase_order_service.client.ProductLookupResponse;
import com.stockflow.purchase_order_service.client.ProductServiceClient;
import com.stockflow.purchase_order_service.client.SupplierServiceClient;
import com.stockflow.purchase_order_service.dto.CreatePurchaseOrderItemRequest;
import com.stockflow.purchase_order_service.dto.CreatePurchaseOrderRequest;
import com.stockflow.purchase_order_service.dto.PurchaseOrderItemResponse;
import com.stockflow.purchase_order_service.dto.PurchaseOrderResponse;
import com.stockflow.purchase_order_service.dto.UpdatePurchaseOrderStatusRequest;
import com.stockflow.purchase_order_service.entity.PurchaseOrder;
import com.stockflow.purchase_order_service.entity.PurchaseOrderItem;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderCreatedEvent;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderCreatedItem;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.purchase_order_service.messaging.event.ReceivedOrderItem;
import com.stockflow.purchase_order_service.messaging.event.StockLowEvent;
import com.stockflow.purchase_order_service.messaging.producer.PurchaseOrderEventProducer;
import com.stockflow.purchase_order_service.repository.PurchaseOrderRepository;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductServiceClient productServiceClient;
    private final SupplierServiceClient supplierServiceClient;
    private final PurchaseOrderEventProducer eventProducer;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            ProductServiceClient productServiceClient,
            SupplierServiceClient supplierServiceClient,
            PurchaseOrderEventProducer eventProducer) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.productServiceClient = productServiceClient;
        this.supplierServiceClient = supplierServiceClient;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest request) {
        validateCreateRequest(request);

        List<Long> productIds = request.getItems().stream()
                .map(CreatePurchaseOrderItemRequest::getProductId)
                .toList();
        supplierServiceClient.verifySupplierProvidesProducts(request.getSupplierId(), productIds);

        PurchaseOrder purchaseOrder = new PurchaseOrder(request.getSupplierId());
        for (CreatePurchaseOrderItemRequest itemRequest : request.getItems()) {
            ProductLookupResponse product = productServiceClient.getProduct(itemRequest.getProductId());
            purchaseOrder.addItem(product.getId(), itemRequest.getQuantity(), product.getUnitPrice());
        }
        purchaseOrder.confirmItems();

        PurchaseOrder savedOrder = purchaseOrderRepository.save(purchaseOrder);
        publishCreated(savedOrder);
        return toResponse(savedOrder);
    }

    @Transactional
    public PurchaseOrderResponse createFromStockLow(StockLowEvent event) {
        if (event.getProductId() == null || event.getSuggestedOrderQuantity() <= 0) {
            throw new PurchaseOrderValidationException("Stock-low event is incomplete");
        }

        Long supplierId = supplierServiceClient.findFirstSupplierIdForProduct(event.getProductId());

        CreatePurchaseOrderItemRequest item = new CreatePurchaseOrderItemRequest();
        item.setProductId(event.getProductId());
        item.setQuantity(event.getSuggestedOrderQuantity());

        CreatePurchaseOrderRequest request = new CreatePurchaseOrderRequest();
        request.setSupplierId(supplierId);
        request.setItems(List.of(item));
        return createPurchaseOrder(request);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderById(Long id) {
        return toResponse(findPurchaseOrderOrThrow(id));
    }

    @Transactional
    public PurchaseOrderResponse updateStatus(Long id, UpdatePurchaseOrderStatusRequest request) {
        if (request == null) {
            throw new PurchaseOrderValidationException("Status request is required");
        }
        PurchaseOrder purchaseOrder = findPurchaseOrderOrThrow(id);
        purchaseOrder.updateStatus(request.getStatus());
        return toResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    @Transactional
    public PurchaseOrderResponse receivePurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = findPurchaseOrderOrThrow(id);
        purchaseOrder.receive();
        PurchaseOrder savedOrder = purchaseOrderRepository.save(purchaseOrder);
        publishReceived(savedOrder);
        return toResponse(savedOrder);
    }

    private void validateCreateRequest(CreatePurchaseOrderRequest request) {
        if (request == null) {
            throw new PurchaseOrderValidationException("Purchase order request is required");
        }
        if (request.getSupplierId() == null) {
            throw new PurchaseOrderValidationException("Supplier ID is required");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new PurchaseOrderValidationException("A purchase order must contain at least one item");
        }
        for (CreatePurchaseOrderItemRequest item : request.getItems()) {
            if (item == null || item.getProductId() == null) {
                throw new PurchaseOrderValidationException("Every item must have a product ID");
            }
            if (item.getQuantity() <= 0) {
                throw new PurchaseOrderValidationException("Item quantity must be greater than zero");
            }
        }
    }

    private PurchaseOrder findPurchaseOrderOrThrow(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new PurchaseOrderNotFoundException(id));
    }

    private PurchaseOrderResponse toResponse(PurchaseOrder purchaseOrder) {
        List<PurchaseOrderItemResponse> items = purchaseOrder.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return new PurchaseOrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getSupplierId(),
                purchaseOrder.getStatus(),
                purchaseOrder.getCreatedAt(),
                purchaseOrder.getReceivedAt(),
                items,
                purchaseOrder.calculateTotalAmount());
    }

    private PurchaseOrderItemResponse toItemResponse(PurchaseOrderItem item) {
        return new PurchaseOrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.calculateLineTotal());
    }

    private void publishCreated(PurchaseOrder purchaseOrder) {
        List<PurchaseOrderCreatedItem> items = purchaseOrder.getItems().stream()
                .map(item -> new PurchaseOrderCreatedItem(item.getProductId(), item.getQuantity()))
                .toList();
        eventProducer.publishCreated(new PurchaseOrderCreatedEvent(
                purchaseOrder.getId(),
                purchaseOrder.getSupplierId(),
                purchaseOrder.getStatus().name(),
                items));
    }

    private void publishReceived(PurchaseOrder purchaseOrder) {
        List<ReceivedOrderItem> items = purchaseOrder.getItems().stream()
                .map(item -> new ReceivedOrderItem(item.getProductId(), item.getQuantity()))
                .toList();
        eventProducer.publishReceived(new PurchaseOrderReceivedEvent(purchaseOrder.getId(), items));
    }
}
