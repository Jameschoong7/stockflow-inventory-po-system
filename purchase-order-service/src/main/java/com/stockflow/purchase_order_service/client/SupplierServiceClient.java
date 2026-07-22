package com.stockflow.purchase_order_service.client;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.stockflow.purchase_order_service.service.DependentServiceUnavailableException;
import com.stockflow.purchase_order_service.service.PurchaseOrderValidationException;

@Component
public class SupplierServiceClient {

    private final RestClient restClient;

    public SupplierServiceClient(@Value("${supplier-service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void verifySupplierProvidesProducts(Long supplierId, List<Long> requestedProductIds) {
        try {
            SupplierLookupResponse response = restClient.get()
                    .uri("/suppliers/{id}", supplierId)
                    .retrieve()
                    .body(SupplierLookupResponse.class);

            if (response == null || response.getId() == null) {
                throw new DependentServiceUnavailableException("Supplier Service returned incomplete supplier data");
            }

            Set<Long> suppliedProductIds = new HashSet<>(
                    response.getProductIds() == null ? List.of() : response.getProductIds());
            for (Long productId : requestedProductIds) {
                if (!suppliedProductIds.contains(productId)) {
                    throw new PurchaseOrderValidationException(
                            "Supplier " + supplierId + " does not provide product " + productId);
                }
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new PurchaseOrderValidationException("Supplier " + supplierId + " does not exist");
            }
            throw new DependentServiceUnavailableException("Supplier Service request failed", exception);
        } catch (RestClientException exception) {
            throw new DependentServiceUnavailableException("Supplier Service is unavailable", exception);
        }
    }

    public Long findFirstSupplierIdForProduct(Long productId) {
        try {
            SupplierLookupResponse[] responses = restClient.get()
                    .uri("/suppliers/by-product/{productId}", productId)
                    .retrieve()
                    .body(SupplierLookupResponse[].class);

            if (responses == null || responses.length == 0 || responses[0].getId() == null) {
                throw new PurchaseOrderValidationException(
                        "No supplier provides product " + productId);
            }
            return responses[0].getId();
        } catch (RestClientResponseException exception) {
            throw new DependentServiceUnavailableException("Supplier Service request failed", exception);
        } catch (RestClientException exception) {
            throw new DependentServiceUnavailableException("Supplier Service is unavailable", exception);
        }
    }
}
