package com.stockflow.purchase_order_service.dto;

import java.math.BigDecimal;

public class PurchaseOrderItemResponse {

    private final Long id;
    private final Long productId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    public PurchaseOrderItemResponse(
            Long id,
            Long productId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
