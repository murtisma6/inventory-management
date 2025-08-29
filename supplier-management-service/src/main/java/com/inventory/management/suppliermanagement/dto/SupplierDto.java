package com.inventory.management.suppliermanagement.dto;

import com.inventory.management.suppliermanagement.model.Supplier;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Supplier Data Transfer Object
 *
 * Used for API requests and responses related to supplier operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDto {

    private Long id;

    @NotBlank(message = "Supplier name is required")
    @Size(min = 2, max = 255, message = "Supplier name must be between 2 and 255 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotBlank(message = "Contact person is required")
    @Size(min = 2, max = 100, message = "Contact person name must be between 2 and 100 characters")
    private String contactPerson;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phone;

    @Size(max = 20, message = "Mobile number cannot exceed 20 characters")
    private String mobile;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @Size(max = 100, message = "State cannot exceed 100 characters")
    private String state;

    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    private String postalCode;

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    private String country;

    @Size(max = 100, message = "Website cannot exceed 100 characters")
    private String website;

    @Size(max = 50, message = "Tax ID cannot exceed 50 characters")
    private String taxId;

    private Supplier.PaymentTerms paymentTerms;
    private String paymentTermsDescription;

    @Min(value = 0, message = "Lead time cannot be negative")
    private Integer leadTimeDays;

    @DecimalMin(value = "0.0", inclusive = false, message = "Minimum order value must be positive")
    private BigDecimal minimumOrderValue;

    @DecimalMin(value = "0.0", inclusive = true, message = "Rating cannot be negative")
    @DecimalMax(value = "5.0", inclusive = true, message = "Rating cannot exceed 5.0")
    private BigDecimal rating;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private String fullAddress;
    private String performanceStatus;
    private Integer totalProductsSupplied;
    private Long activePurchaseOrdersCount;

    private List<SupplierProductDto> supplierProducts;
    private List<PurchaseOrderDto> recentPurchaseOrders;

    /**
     * DTO for creating new suppliers
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSupplierDto {

        @NotBlank(message = "Supplier name is required")
        @Size(min = 2, max = 255, message = "Supplier name must be between 2 and 255 characters")
        private String name;

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        private String description;

        @NotBlank(message = "Contact person is required")
        @Size(min = 2, max = 100, message = "Contact person name must be between 2 and 100 characters")
        private String contactPerson;

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        private String email;

        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phone;

        @Size(max = 20, message = "Mobile number cannot exceed 20 characters")
        private String mobile;

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 100, message = "City cannot exceed 100 characters")
        private String city;

        @Size(max = 100, message = "State cannot exceed 100 characters")
        private String state;

        @Size(max = 20, message = "Postal code cannot exceed 20 characters")
        private String postalCode;

        @Size(max = 100, message = "Country cannot exceed 100 characters")
        private String country;

        @Size(max = 100, message = "Website cannot exceed 100 characters")
        private String website;

        @Size(max = 50, message = "Tax ID cannot exceed 50 characters")
        private String taxId;

        private Supplier.PaymentTerms paymentTerms;

        @Min(value = 0, message = "Lead time cannot be negative")
        @Builder.Default
        private Integer leadTimeDays = 0;

        @DecimalMin(value = "0.0", inclusive = false, message = "Minimum order value must be positive")
        private BigDecimal minimumOrderValue;

        @Builder.Default
        private Boolean isActive = true;
    }

    /**
     * DTO for updating existing suppliers
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateSupplierDto {

        @Size(min = 2, max = 255, message = "Supplier name must be between 2 and 255 characters")
        private String name;

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        private String description;

        @Size(min = 2, max = 100, message = "Contact person name must be between 2 and 100 characters")
        private String contactPerson;

        @Email(message = "Email should be valid")
        private String email;

        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phone;

        @Size(max = 20, message = "Mobile number cannot exceed 20 characters")
        private String mobile;

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 100, message = "City cannot exceed 100 characters")
        private String city;

        @Size(max = 100, message = "State cannot exceed 100 characters")
        private String state;

        @Size(max = 20, message = "Postal code cannot exceed 20 characters")
        private String postalCode;

        @Size(max = 100, message = "Country cannot exceed 100 characters")
        private String country;

        @Size(max = 100, message = "Website cannot exceed 100 characters")
        private String website;

        @Size(max = 50, message = "Tax ID cannot exceed 50 characters")
        private String taxId;

        private Supplier.PaymentTerms paymentTerms;

        @Min(value = 0, message = "Lead time cannot be negative")
        private Integer leadTimeDays;

        @DecimalMin(value = "0.0", inclusive = false, message = "Minimum order value must be positive")
        private BigDecimal minimumOrderValue;

        private Boolean isActive;
    }

    /**
     * Summary DTO for supplier lists
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierSummaryDto {
        private Long id;
        private String name;
        private String contactPerson;
        private String email;
        private String phone;
        private BigDecimal rating;
        private String performanceStatus;
        private Boolean isActive;
        private Integer totalProductsSupplied;
        private Long activePurchaseOrdersCount;
    }
}