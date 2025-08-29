package com.inventory.management.suppliermanagement.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Supplier Product Data Transfer Object
 *
 * Used for API requests and responses related to supplier product operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierProductDto {

    private Long id;
    private Long supplierId;
    private String supplierName;

    private Long productId;
    private String productName;
    private String productSku;

    @Size(max = 50, message = "Supplier SKU cannot exceed 50 characters")
    private String supplierSku;

    @NotNull(message = "Supplier price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Supplier price must be positive")
    @Digits(integer = 10, fraction = 2, message = "Supplier price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal supplierPrice;

    @Size(max = 10, message = "Currency cannot exceed 10 characters")
    private String currency;

    @Min(value = 1, message = "Minimum order quantity must be at least 1")
    private Integer minimumOrderQuantity;

    @Min(value = 0, message = "Lead time cannot be negative")
    private Integer leadTimeDays;

    @DecimalMin(value = "0.0", inclusive = true, message = "Discount percentage cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Discount percentage cannot exceed 100%")
    private BigDecimal discountPercentage;

    @Size(max = 50, message = "Unit of measure cannot exceed 50 characters")
    private String unitOfMeasure;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private BigDecimal discountedPrice;
    private BigDecimal savingsAmount;
    private BigDecimal savingsPercentage;
    private String availabilityStatus;
    private Boolean isPreferredSupplier;

    /**
     * DTO for creating supplier products
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSupplierProductDto {

        @NotNull(message = "Product ID is required")
        private Long productId;

        @Size(max = 50, message = "Supplier SKU cannot exceed 50 characters")
        private String supplierSku;

        @NotNull(message = "Supplier price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Supplier price must be positive")
        @Digits(integer = 10, fraction = 2, message = "Supplier price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal supplierPrice;

        @Size(max = 10, message = "Currency cannot exceed 10 characters")
        @Builder.Default
        private String currency = "USD";

        @Min(value = 1, message = "Minimum order quantity must be at least 1")
        @Builder.Default
        private Integer minimumOrderQuantity = 1;

        @Min(value = 0, message = "Lead time cannot be negative")
        @Builder.Default
        private Integer leadTimeDays = 0;

        @DecimalMin(value = "0.0", inclusive = true, message = "Discount percentage cannot be negative")
        @DecimalMax(value = "100.0", inclusive = true, message = "Discount percentage cannot exceed 100%")
        @Builder.Default
        private BigDecimal discountPercentage = BigDecimal.ZERO;

        @Size(max = 50, message = "Unit of measure cannot exceed 50 characters")
        private String unitOfMeasure;

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;

        @Builder.Default
        private Boolean isActive = true;
    }

    /**
     * DTO for updating supplier products
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateSupplierProductDto {

        @Size(max = 50, message = "Supplier SKU cannot exceed 50 characters")
        private String supplierSku;

        @DecimalMin(value = "0.0", inclusive = false, message = "Supplier price must be positive")
        @Digits(integer = 10, fraction = 2, message = "Supplier price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal supplierPrice;

        @Size(max = 10, message = "Currency cannot exceed 10 characters")
        private String currency;

        @Min(value = 1, message = "Minimum order quantity must be at least 1")
        private Integer minimumOrderQuantity;

        @Min(value = 0, message = "Lead time cannot be negative")
        private Integer leadTimeDays;

        @DecimalMin(value = "0.0", inclusive = true, message = "Discount percentage cannot be negative")
        @DecimalMax(value = "100.0", inclusive = true, message = "Discount percentage cannot exceed 100%")
        private BigDecimal discountPercentage;

        @Size(max = 50, message = "Unit of measure cannot exceed 50 characters")
        private String unitOfMeasure;

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;

        private Boolean isActive;
    }

    /**
     * DTO for bulk price updates
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkPriceUpdateDto {

        @NotNull(message = "Supplier ID is required")
        private Long supplierId;

        @DecimalMin(value = "0.0", inclusive = false, message = "Price increase must be positive")
        @Digits(integer = 5, fraction = 2, message = "Price increase must have at most 5 integer digits and 2 decimal places")
        private BigDecimal priceIncreasePercentage;

        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        private String reason;

        // List of product IDs to update (if null, update all products for the supplier)
        private java.util.List<Long> productIds;
    }

    /**
     * Summary DTO for supplier product lists
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierProductSummaryDto {
        private Long id;
        private Long supplierId;
        private String supplierName;
        private Long productId;
        private String productName;
        private String productSku;
        private BigDecimal supplierPrice;
        private BigDecimal discountedPrice;
        private Integer minimumOrderQuantity;
        private Boolean isActive;
        private Boolean isPreferredSupplier;
    }
}