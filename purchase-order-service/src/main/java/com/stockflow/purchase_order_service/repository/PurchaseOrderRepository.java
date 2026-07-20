package com.stockflow.purchase_order_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockflow.purchase_order_service.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
}
