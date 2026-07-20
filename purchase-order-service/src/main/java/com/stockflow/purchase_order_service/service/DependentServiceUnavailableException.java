package com.stockflow.purchase_order_service.service;

public class DependentServiceUnavailableException extends RuntimeException {

    public DependentServiceUnavailableException(String message) {
        super(message);
    }

    public DependentServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
