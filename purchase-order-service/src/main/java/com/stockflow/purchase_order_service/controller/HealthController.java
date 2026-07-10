package com.stockflow.purchase_order_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        // TODO: Add purchase order endpoints and Kafka event handlers.
        return "Purchase Order Service is running";
    }
}
