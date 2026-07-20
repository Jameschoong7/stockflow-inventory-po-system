package com.stockflow.purchase_order_service.service;

public class PurchaseOrderValidationException extends RuntimeException {

    public PurchaseOrderValidationException(String message) {
        super(message);
    }
}
