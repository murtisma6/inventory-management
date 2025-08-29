package com.inventory.management.productcatalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Product Summary Data Transfer Object
 *
 * Lightweight representation of a product for lists and summaries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummaryDto {

    private Long id;
    private String sku;
    private String name;
    private String categoryName;
    private BigDecimal sellingPrice;
    private Boolean isActive;

    /**
     * DTO for product search results
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSearchDto {
        private Long id;
        private String sku;
        private String name;
        private String description;
        private String categoryName;
        private BigDecimal sellingPrice;
        private Boolean isActive;

        // Search relevance score (for future use with search engines)
        private Double relevanceScore;
    }
}