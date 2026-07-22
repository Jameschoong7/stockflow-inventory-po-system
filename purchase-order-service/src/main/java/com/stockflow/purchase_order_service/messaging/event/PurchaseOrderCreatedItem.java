package com.stockflow.purchase_order_service.messaging.event;

public class PurchaseOrderCreatedItem {

    private Long productId;
    private int quantity;

    public PurchaseOrderCreatedItem() {
    }

    public PurchaseOrderCreatedItem(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
