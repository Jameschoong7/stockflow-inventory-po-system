package com.stock.supplier_service.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SupplierTests {

    @Test
    void createsSupplierWithContactValueObject() {
        ContactDetails contact = new ContactDetails(
                "Amy Tan",
                "sales@paperco.test",
                "012-3456789",
                "Kuala Lumpur");

        Supplier supplier = new Supplier("  PaperCo  ", contact);

        assertEquals("PaperCo", supplier.getName());
        assertEquals("sales@paperco.test", supplier.getContactDetails().getEmail());
    }

    @Test
    void rejectsDuplicateProductRelationship() {
        Supplier supplier = createSupplier();
        supplier.linkProduct(1L);

        assertThrows(IllegalArgumentException.class, () -> supplier.linkProduct(1L));
        assertEquals(1, supplier.getProducts().size());
    }

    @Test
    void unlinksExistingProduct() {
        Supplier supplier = createSupplier();
        supplier.linkProduct(1L);

        supplier.unlinkProduct(1L);

        assertEquals(0, supplier.getProducts().size());
    }

    private Supplier createSupplier() {
        return new Supplier(
                "PaperCo",
                new ContactDetails("Amy Tan", "sales@paperco.test", "012-3456789", "Kuala Lumpur"));
    }
}
