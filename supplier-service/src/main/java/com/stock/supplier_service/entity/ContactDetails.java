package com.stock.supplier_service.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class ContactDetails {

    private String contactPerson;
    private String email;
    private String phone;
    private String address;

    protected ContactDetails() {
    }

    public ContactDetails(String contactPerson, String email, String phone, String address) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Supplier email is required");
        }

        this.contactPerson = normalise(contactPerson);
        this.email = email.trim();
        this.phone = normalise(phone);
        this.address = normalise(address);
    }

    private String normalise(String value) {
        return value == null ? null : value.trim();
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
}
