package com.stockflow.purchase_order_service.dto;

import com.stockflow.purchase_order_service.entity.PurchaseOrderStatus;

public class UpdatePurchaseOrderStatusRequest {

    private PurchaseOrderStatus status;

    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseOrderStatus status) {
        this.status = status;
    }
}
