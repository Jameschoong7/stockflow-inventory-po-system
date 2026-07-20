package com.stockflow.purchase_order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.stockflow.purchase_order_service.entity.PurchaseOrderStatus;

public class PurchaseOrderResponse {

    private final Long id;
    private final Long supplierId;
    private final PurchaseOrderStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime receivedAt;
    private final List<PurchaseOrderItemResponse> items;
    private final BigDecimal totalAmount;

    public PurchaseOrderResponse(
            Long id,
            Long supplierId,
            PurchaseOrderStatus status,
            LocalDateTime createdAt,
            LocalDateTime receivedAt,
            List<PurchaseOrderItemResponse> items,
            BigDecimal totalAmount) {
        this.id = id;
        this.supplierId = supplierId;
        this.status = status;
        this.createdAt = createdAt;
        this.receivedAt = receivedAt;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    public Long getId() {
        return id;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public List<PurchaseOrderItemResponse> getItems() {
        return items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
