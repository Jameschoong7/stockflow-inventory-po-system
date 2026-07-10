package com.stockflow.product_service.dto;

public class ReorderLevelResponse {

    private Long productId;
    private Integer reorderLevel;

    public ReorderLevelResponse(Long productId, Integer reorderLevel) {
        this.productId = productId;
        this.reorderLevel = reorderLevel;
    }

    public Long getProductId() {
        return productId;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }
}
