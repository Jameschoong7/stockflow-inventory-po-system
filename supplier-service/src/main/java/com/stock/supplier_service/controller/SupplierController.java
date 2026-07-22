package com.stock.supplier_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.stock.supplier_service.dto.LinkProductRequest;
import com.stock.supplier_service.dto.SupplierRequest;
import com.stock.supplier_service.dto.SupplierResponse;
import com.stock.supplier_service.service.SupplierService;

@RestController
@RequestMapping("/suppliers")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse createSupplier(@RequestBody SupplierRequest request) {
        return supplierService.createSupplier(request);
    }

    @GetMapping
    public List<SupplierResponse> getAllSuppliers() {
        return supplierService.getAllSuppliers();
    }

    @GetMapping("/{id}")
    public SupplierResponse getSupplierById(@PathVariable Long id) {
        return supplierService.getSupplierById(id);
    }

    @GetMapping("/by-product/{productId}")
    public List<SupplierResponse> getSuppliersByProduct(@PathVariable Long productId) {
        return supplierService.getSuppliersByProduct(productId);
    }

    @PutMapping("/{id}")
    public SupplierResponse updateSupplier(
            @PathVariable Long id,
            @RequestBody SupplierRequest request) {
        return supplierService.updateSupplier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
    }

    @PostMapping("/{id}/products")
    public SupplierResponse linkProduct(
            @PathVariable Long id,
            @RequestBody LinkProductRequest request) {
        return supplierService.linkProduct(id, request);
    }

    @DeleteMapping("/{id}/products/{productId}")
    public SupplierResponse unlinkProduct(
            @PathVariable Long id,
            @PathVariable Long productId) {
        return supplierService.unlinkProduct(id, productId);
    }
}
