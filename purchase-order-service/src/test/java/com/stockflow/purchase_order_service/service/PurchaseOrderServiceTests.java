package com.stockflow.purchase_order_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stockflow.purchase_order_service.client.ProductLookupResponse;
import com.stockflow.purchase_order_service.client.ProductServiceClient;
import com.stockflow.purchase_order_service.client.SupplierServiceClient;
import com.stockflow.purchase_order_service.dto.CreatePurchaseOrderItemRequest;
import com.stockflow.purchase_order_service.dto.CreatePurchaseOrderRequest;
import com.stockflow.purchase_order_service.dto.PurchaseOrderResponse;
import com.stockflow.purchase_order_service.entity.PurchaseOrder;
import com.stockflow.purchase_order_service.messaging.producer.PurchaseOrderEventProducer;
import com.stockflow.purchase_order_service.repository.PurchaseOrderRepository;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceTests {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private SupplierServiceClient supplierServiceClient;

    @Mock
    private PurchaseOrderEventProducer eventProducer;

    private PurchaseOrderService purchaseOrderService;

    @BeforeEach
    void setUp() {
        purchaseOrderService = new PurchaseOrderService(
                purchaseOrderRepository,
                productServiceClient,
                supplierServiceClient,
                eventProducer);
    }

    @Test
    void createsOrderUsingValidatedSupplierAndProductPrice() {
        CreatePurchaseOrderRequest request = createRequest();
        ProductLookupResponse product = new ProductLookupResponse();
        product.setId(1L);
        product.setName("A4 Paper");
        product.setUnitPrice(new BigDecimal("12.50"));

        when(productServiceClient.getProduct(1L)).thenReturn(product);
        when(purchaseOrderRepository.save(any(PurchaseOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseOrderResponse response = purchaseOrderService.createPurchaseOrder(request);

        verify(supplierServiceClient).verifySupplierProvidesProducts(1L, List.of(1L));
        verify(productServiceClient).getProduct(1L);
        verify(eventProducer).publishCreated(any());
        assertEquals(new BigDecimal("125.00"), response.getTotalAmount());
        assertEquals(new BigDecimal("12.50"), response.getItems().get(0).getUnitPrice());
    }

    private CreatePurchaseOrderRequest createRequest() {
        CreatePurchaseOrderItemRequest item = new CreatePurchaseOrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(10);

        CreatePurchaseOrderRequest request = new CreatePurchaseOrderRequest();
        request.setSupplierId(1L);
        request.setItems(List.of(item));
        return request;
    }
}
