package com.stockflow.inventory_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.stockflow.inventory_service.service.InventoryValidationException;
import com.stockflow.inventory_service.service.ProductServiceUnavailableException;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(@Value("${product-service.base-url}") String productServiceBaseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(productServiceBaseUrl)
                .build();
    }

    public int getReorderLevel(Long productId) {
        try {
            ProductReorderResponse response = restClient.get()
                    .uri("/products/{id}/reorder-level", productId)
                    .retrieve()
                    .body(ProductReorderResponse.class);

            if (response == null) {
                throw new ProductServiceUnavailableException("Product Service returned an empty response");
            }
            return response.getReorderLevel();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new InventoryValidationException("Product " + productId + " does not exist");
            }
            throw new ProductServiceUnavailableException("Product Service request failed", exception);
        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException("Product Service is unavailable", exception);
        }
    }

    public ProductDetailsResponse getProduct(Long productId) {
        try {
            ProductDetailsResponse response = restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductDetailsResponse.class);

            if (response == null || response.getId() == null) {
                throw new ProductServiceUnavailableException("Product Service returned an empty response");
            }
            return response;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new InventoryValidationException("Product " + productId + " does not exist");
            }
            throw new ProductServiceUnavailableException("Product Service request failed", exception);
        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException("Product Service is unavailable", exception);
        }
    }
}
