package com.stockflow.purchase_order_service.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class PurchaseOrderTests {

    @Test
    void calculatesTotalFromAllItems() {
        PurchaseOrder order = new PurchaseOrder(1L);
        order.addItem(1L, 10, new BigDecimal("12.50"));
        order.addItem(2L, 2, new BigDecimal("5.00"));

        assertEquals(new BigDecimal("135.00"), order.calculateTotalAmount());
    }

    @Test
    void rejectsDuplicateProducts() {
        PurchaseOrder order = new PurchaseOrder(1L);
        order.addItem(1L, 10, new BigDecimal("12.50"));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.addItem(1L, 5, new BigDecimal("12.50")));
    }

    @Test
    void receivesAnOrderedPurchaseOrder() {
        PurchaseOrder order = createOrder();
        order.updateStatus(PurchaseOrderStatus.ORDERED);

        order.receive();

        assertEquals(PurchaseOrderStatus.RECEIVED, order.getStatus());
        assertNotNull(order.getReceivedAt());
    }

    @Test
    void cannotReceiveACancelledPurchaseOrder() {
        PurchaseOrder order = createOrder();
        order.updateStatus(PurchaseOrderStatus.CANCELLED);

        assertThrows(IllegalArgumentException.class, order::receive);
    }

    @Test
    void statusEndpointCannotBypassReceiveOperation() {
        PurchaseOrder order = createOrder();
        order.updateStatus(PurchaseOrderStatus.ORDERED);

        assertThrows(
                IllegalArgumentException.class,
                () -> order.updateStatus(PurchaseOrderStatus.RECEIVED));
    }

    private PurchaseOrder createOrder() {
        PurchaseOrder order = new PurchaseOrder(1L);
        order.addItem(1L, 10, new BigDecimal("12.50"));
        return order;
    }
}
