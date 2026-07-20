package com.stockflow.purchase_order_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.stockflow.purchase_order_service.service.DependentServiceUnavailableException;
import com.stockflow.purchase_order_service.service.PurchaseOrderValidationException;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(@Value("${product-service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public ProductLookupResponse getProduct(Long productId) {
        try {
            ProductLookupResponse response = restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductLookupResponse.class);

            if (response == null || response.getId() == null || response.getUnitPrice() == null) {
                throw new DependentServiceUnavailableException("Product Service returned incomplete product data");
            }
            return response;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new PurchaseOrderValidationException("Product " + productId + " does not exist");
            }
            throw new DependentServiceUnavailableException("Product Service request failed", exception);
        } catch (RestClientException exception) {
            throw new DependentServiceUnavailableException("Product Service is unavailable", exception);
        }
    }
}
