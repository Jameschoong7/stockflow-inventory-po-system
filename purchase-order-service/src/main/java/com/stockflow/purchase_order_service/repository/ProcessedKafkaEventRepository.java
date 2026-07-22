package com.stockflow.purchase_order_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockflow.purchase_order_service.entity.ProcessedKafkaEvent;

public interface ProcessedKafkaEventRepository extends JpaRepository<ProcessedKafkaEvent, String> {
}
