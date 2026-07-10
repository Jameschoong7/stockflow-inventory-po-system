package com.stockflow.product_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.stockflow.product_service.dto.ProductRequest;
import com.stockflow.product_service.dto.ProductResponse;
import com.stockflow.product_service.dto.ReorderLevelResponse;
import com.stockflow.product_service.entity.Product;
import com.stockflow.product_service.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getCategory(),
                request.getUnitPrice(),
                request.getReorderLevel(),
                request.getUnit());

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);

        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setUnitPrice(request.getUnitPrice());
        product.setReorderLevel(request.getReorderLevel());
        product.setUnit(request.getUnit());

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }

    public ReorderLevelResponse getReorderLevel(Long id) {
        Product product = findProductOrThrow(id);
        return new ReorderLevelResponse(product.getId(), product.getReorderLevel());
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getUnitPrice(),
                product.getReorderLevel(),
                product.getUnit());
    }
}
