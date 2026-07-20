package com.stock.supplier_service.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Embedded
    private ContactDetails contactDetails;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "supplier_id", nullable = false)
    @OrderBy("productId ASC")
    private List<SupplierProduct> products = new ArrayList<>();

    protected Supplier() {
    }

    public Supplier(String name, ContactDetails contactDetails) {
        updateDetails(name, contactDetails);
    }

    public void updateDetails(String name, ContactDetails contactDetails) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Supplier name is required");
        }
        if (contactDetails == null) {
            throw new IllegalArgumentException("Contact details are required");
        }

        this.name = name.trim();
        this.contactDetails = contactDetails;
    }

    public void linkProduct(Long productId) {
        boolean alreadyLinked = products.stream()
                .anyMatch(product -> product.getProductId().equals(productId));

        if (alreadyLinked) {
            throw new IllegalArgumentException("Product " + productId + " is already linked to this supplier");
        }

        products.add(new SupplierProduct(productId));
    }

    public void unlinkProduct(Long productId) {
        boolean removed = products.removeIf(product -> product.getProductId().equals(productId));
        if (!removed) {
            throw new IllegalArgumentException("Product " + productId + " is not linked to this supplier");
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ContactDetails getContactDetails() {
        return contactDetails;
    }

    public List<SupplierProduct> getProducts() {
        return Collections.unmodifiableList(products);
    }
}
