package com.stockflow.purchase_order_service.messaging.event;

public class ReceivedOrderItem {

    private Long productId;
    private int receivedQuantity;

    public ReceivedOrderItem() {
    }

    public ReceivedOrderItem(Long productId, int receivedQuantity) {
        this.productId = productId;
        this.receivedQuantity = receivedQuantity;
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
