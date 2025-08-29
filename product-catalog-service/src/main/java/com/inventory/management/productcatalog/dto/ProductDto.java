package com.inventory.management.productcatalog.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product Data Transfer Object
 *
 * Used for API requests and responses related to product operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {

    private Long id;

    @NotBlank(message = "SKU is required")
    @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 255, message = "Product name must be between 2 and 255 characters")
    private String name;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
    private String categoryName;
    private String categoryFullPath;

    @NotBlank(message = "Unit of measure is required")
    @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
    private String unitOfMeasure;

    @DecimalMin(value = "0.0", inclusive = false, message = "Unit cost must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 10 integer digits and 2 decimal places")
    private BigDecimal unitCost;

    @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal sellingPrice;

    @Min(value = 0, message = "Minimum stock level cannot be negative")
    private Integer minStockLevel;

    @Min(value = 0, message = "Maximum stock level cannot be negative")
    private Integer maxStockLevel;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private BigDecimal profitMargin;
    private String fullPath;

    /**
     * DTO for creating new products
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateProductDto {

        @NotBlank(message = "SKU is required")
        @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
        private String sku;

        @NotBlank(message = "Product name is required")
        @Size(min = 2, max = 255, message = "Product name must be between 2 and 255 characters")
        private String name;

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        private String description;

        @NotNull(message = "Category ID is required")
        private Long categoryId;

        @NotBlank(message = "Unit of measure is required")
        @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
        private String unitOfMeasure;

        @DecimalMin(value = "0.0", inclusive = false, message = "Unit cost must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 10 integer digits and 2 decimal places")
        private BigDecimal unitCost;

        @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal sellingPrice;

        @Min(value = 0, message = "Minimum stock level cannot be negative")
        @Builder.Default
        private Integer minStockLevel = 0;

        @Min(value = 0, message = "Maximum stock level cannot be negative")
        private Integer maxStockLevel;

        @Builder.Default
        private Boolean isActive = true;
    }

    /**
     * DTO for updating existing products
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProductDto {

        @Size(min = 2, max = 255, message = "Product name must be between 2 and 255 characters")
        private String name;

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        private String description;

        private Long categoryId;

        @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
        private String unitOfMeasure;

        @DecimalMin(value = "0.0", inclusive = false, message = "Unit cost must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 10 integer digits and 2 decimal places")
        private BigDecimal unitCost;

        @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal sellingPrice;

        @Min(value = 0, message = "Minimum stock level cannot be negative")
        private Integer minStockLevel;

        @Min(value = 0, message = "Maximum stock level cannot be negative")
        private Integer maxStockLevel;

        private Boolean isActive;
    }
}