package com.stock.supplier_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stock.supplier_service.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findDistinctByProductsProductId(Long productId);
}
