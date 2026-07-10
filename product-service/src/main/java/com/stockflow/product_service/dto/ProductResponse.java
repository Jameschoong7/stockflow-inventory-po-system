package com.stockflow.product_service.dto;

import java.math.BigDecimal;

public class ProductResponse {

    private Long id;
    private String name;
    private String category;
    private BigDecimal unitPrice;
    private Integer reorderLevel;
    private String unit;

    public ProductResponse(Long id, String name, String category, BigDecimal unitPrice, Integer reorderLevel,
            String unit) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.reorderLevel = reorderLevel;
        this.unit = unit;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public String getUnit() {
        return unit;
    }
}
