package com.stockflow.purchase_order_service.dto;

import java.util.List;

public class CreatePurchaseOrderRequest {

    private Long supplierId;
    private List<CreatePurchaseOrderItemRequest> items;

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public List<CreatePurchaseOrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CreatePurchaseOrderItemRequest> items) {
        this.items = items;
    }
}
