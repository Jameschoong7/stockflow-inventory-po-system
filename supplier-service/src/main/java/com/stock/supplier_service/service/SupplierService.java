package com.stock.supplier_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stock.supplier_service.client.ProductServiceClient;
import com.stock.supplier_service.dto.LinkProductRequest;
import com.stock.supplier_service.dto.SupplierRequest;
import com.stock.supplier_service.dto.SupplierResponse;
import com.stock.supplier_service.entity.ContactDetails;
import com.stock.supplier_service.entity.Supplier;
import com.stock.supplier_service.repository.SupplierRepository;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductServiceClient productServiceClient;

    public SupplierService(
            SupplierRepository supplierRepository,
            ProductServiceClient productServiceClient) {
        this.supplierRepository = supplierRepository;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        Supplier supplier = new Supplier(
                requireRequest(request).getName(),
                toContactDetails(request));

        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> getAllSuppliers() {
        return supplierRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupplierResponse getSupplierById(Long id) {
        return toResponse(findSupplierOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> getSuppliersByProduct(Long productId) {
        return supplierRepository.findDistinctByProductsProductId(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = findSupplierOrThrow(id);
        supplier.updateDetails(
                requireRequest(request).getName(),
                toContactDetails(request));

        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public void deleteSupplier(Long id) {
        supplierRepository.delete(findSupplierOrThrow(id));
    }

    @Transactional
    public SupplierResponse linkProduct(Long id, LinkProductRequest request) {
        if (request == null || request.getProductId() == null) {
            throw new SupplierValidationException("Product ID is required");
        }

        Supplier supplier = findSupplierOrThrow(id);
        productServiceClient.verifyProductExists(request.getProductId());
        supplier.linkProduct(request.getProductId());

        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse unlinkProduct(Long id, Long productId) {
        Supplier supplier = findSupplierOrThrow(id);
        supplier.unlinkProduct(productId);
        return toResponse(supplierRepository.save(supplier));
    }

    private SupplierRequest requireRequest(SupplierRequest request) {
        if (request == null) {
            throw new SupplierValidationException("Supplier request is required");
        }
        return request;
    }

    private ContactDetails toContactDetails(SupplierRequest request) {
        return new ContactDetails(
                request.getContactPerson(),
                request.getEmail(),
                request.getPhone(),
                request.getAddress());
    }

    private Supplier findSupplierOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private SupplierResponse toResponse(Supplier supplier) {
        ContactDetails contactDetails = supplier.getContactDetails();
        List<Long> productIds = supplier.getProducts()
                .stream()
                .map(product -> product.getProductId())
                .toList();

        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                contactDetails.getContactPerson(),
                contactDetails.getEmail(),
                contactDetails.getPhone(),
                contactDetails.getAddress(),
                productIds);
    }
}
