package com.stock.supplier_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.stock.supplier_service.service.ProductServiceUnavailableException;
import com.stock.supplier_service.service.SupplierValidationException;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(@Value("${product-service.base-url}") String productServiceBaseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(productServiceBaseUrl)
                .build();
    }

    public void verifyProductExists(Long productId) {
        try {
            ProductLookupResponse response = restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductLookupResponse.class);

            if (response == null || response.getId() == null) {
                throw new ProductServiceUnavailableException("Product Service returned an empty response");
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new SupplierValidationException("Product " + productId + " does not exist");
            }
            throw new ProductServiceUnavailableException("Product Service request failed", exception);
        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException("Product Service is unavailable", exception);
        }
    }
}
