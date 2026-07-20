package com.stock.supplier_service.dto;

import java.util.List;

public class SupplierResponse {

    private Long id;
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private List<Long> productIds;

    public SupplierResponse(
            Long id,
            String name,
            String contactPerson,
            String email,
            String phone,
            String address,
            List<Long> productIds) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.productIds = productIds;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public List<Long> getProductIds() {
        return productIds;
    }
}
