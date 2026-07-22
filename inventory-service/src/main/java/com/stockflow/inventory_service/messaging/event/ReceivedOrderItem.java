package com.stockflow.inventory_service.messaging.event;

public class ReceivedOrderItem {

    private Long productId;
    private int receivedQuantity;

    public ReceivedOrderItem() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(int receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
    }
}
