package com.stock.supplier_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stock.supplier_service.client.ProductServiceClient;
import com.stock.supplier_service.dto.LinkProductRequest;
import com.stock.supplier_service.dto.SupplierRequest;
import com.stock.supplier_service.dto.SupplierResponse;
import com.stock.supplier_service.entity.ContactDetails;
import com.stock.supplier_service.entity.Supplier;
import com.stock.supplier_service.repository.SupplierRepository;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTests {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    private SupplierService supplierService;

    @BeforeEach
    void setUp() {
        supplierService = new SupplierService(supplierRepository, productServiceClient);
    }

    @Test
    void createsSupplier() {
        SupplierRequest request = createRequest();
        when(supplierRepository.save(any(Supplier.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponse response = supplierService.createSupplier(request);

        assertEquals("PaperCo", response.getName());
        assertEquals("sales@paperco.test", response.getEmail());
    }

    @Test
    void verifiesProductBeforeLinkingIt() {
        Supplier supplier = new Supplier(
                "PaperCo",
                new ContactDetails("Amy Tan", "sales@paperco.test", "012-3456789", "Kuala Lumpur"));
        LinkProductRequest request = new LinkProductRequest();
        request.setProductId(1L);

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.save(supplier)).thenReturn(supplier);

        SupplierResponse response = supplierService.linkProduct(1L, request);

        verify(productServiceClient).verifyProductExists(1L);
        assertEquals(1L, response.getProductIds().get(0));
    }

    private SupplierRequest createRequest() {
        SupplierRequest request = new SupplierRequest();
        request.setName("PaperCo");
        request.setContactPerson("Amy Tan");
        request.setEmail("sales@paperco.test");
        request.setPhone("012-3456789");
        request.setAddress("Kuala Lumpur");
        return request;
    }
}
