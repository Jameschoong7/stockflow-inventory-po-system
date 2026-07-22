package com.stockflow.inventory_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockflow.inventory_service.entity.ProcessedKafkaEvent;

public interface ProcessedKafkaEventRepository extends JpaRepository<ProcessedKafkaEvent, String> {
}
