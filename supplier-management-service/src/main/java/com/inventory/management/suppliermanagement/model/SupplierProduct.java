package com.inventory.management.suppliermanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Supplier Product Entity
 *
 * Represents a product supplied by a specific supplier with supplier-specific
 * pricing, terms, and availability information.
 */
@Entity
@Table(name = "supplier_products", indexes = {
    @Index(name = "idx_supplier_product_supplier", columnList = "supplier_id"),
    @Index(name = "idx_supplier_product_product", columnList = "product_id"),
    @Index(name = "idx_supplier_product_sku", columnList = "supplier_sku"),
    @Index(name = "idx_supplier_product_active", columnList = "is_active"),
    @Index(name = "idx_supplier_product_price", columnList = "supplier_price")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Size(max = 50, message = "Supplier SKU cannot exceed 50 characters")
    @Column(name = "supplier_sku", length = 50)
    private String supplierSku;

    @NotNull(message = "Supplier price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Supplier price must be positive")
    @Digits(integer = 10, fraction = 2, message = "Supplier price must have at most 10 integer digits and 2 decimal places")
    @Column(name = "supplier_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal supplierPrice;

    @Size(max = 10, message = "Currency cannot exceed 10 characters")
    @Column(name = "currency", length = 10)
    @Builder.Default
    private String currency = "USD";

    @Min(value = 1, message = "Minimum order quantity must be at least 1")
    @Column(name = "minimum_order_quantity")
    @Builder.Default
    private Integer minimumOrderQuantity = 1;

    @Min(value = 0, message = "Lead time cannot be negative")
    @Column(name = "lead_time_days")
    @Builder.Default
    private Integer leadTimeDays = 0;

    @DecimalMin(value = "0.0", inclusive = true, message = "Discount percentage cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Discount percentage cannot exceed 100%")
    @Column(name = "discount_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Size(max = 50, message = "Unit of measure cannot exceed 50 characters")
    @Column(name = "unit_of_measure", length = 50)
    private String unitOfMeasure;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Calculate the discounted price
     */
    public BigDecimal getDiscountedPrice() {
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) == 0) {
            return supplierPrice;
        }
        BigDecimal discountAmount = supplierPrice.multiply(discountPercentage.divide(BigDecimal.valueOf(100)));
        return supplierPrice.subtract(discountAmount);
    }

    /**
     * Calculate price for a specific quantity (considering MOQ and discounts)
     */
    public BigDecimal calculatePriceForQuantity(int quantity) {
        if (quantity < minimumOrderQuantity) {
            throw new IllegalArgumentException(
                String.format("Quantity %d is below minimum order quantity %d", quantity, minimumOrderQuantity));
        }
        return getDiscountedPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Check if quantity meets minimum order requirements
     */
    public boolean meetsMinimumOrderQuantity(int quantity) {
        return quantity >= minimumOrderQuantity;
    }

    /**
     * Get the effective lead time (supplier's lead time or fallback to supplier's default)
     */
    public int getEffectiveLeadTime() {
        if (leadTimeDays != null && leadTimeDays > 0) {
            return leadTimeDays;
        }
        return supplier != null ? supplier.getLeadTimeDays() : 0;
    }

    /**
     * Check if the supplier product is preferred (lowest price among active suppliers)
     * This would typically be calculated by comparing with other supplier products
     */
    public boolean isPreferredSupplier() {
        // This would be implemented with a service method that compares prices
        return false;
    }

    /**
     * Get supplier product availability status
     */
    public String getAvailabilityStatus() {
        if (!isActive) {
            return "Inactive";
        }
        if (supplier != null && !supplier.getIsActive()) {
            return "Supplier Inactive";
        }
        return "Available";
    }

    /**
     * Calculate savings compared to regular price
     */
    public BigDecimal getSavingsAmount() {
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return supplierPrice.multiply(discountPercentage.divide(BigDecimal.valueOf(100)));
    }

    /**
     * Get savings percentage
     */
    public BigDecimal getSavingsPercentage() {
        if (supplierPrice == null || supplierPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal regularPrice = supplierPrice;
        BigDecimal discountedPrice = getDiscountedPrice();
        BigDecimal savings = regularPrice.subtract(discountedPrice);
        return savings.divide(regularPrice, 4, BigDecimal.ROUND_HALF_UP)
                     .multiply(BigDecimal.valueOf(100));
    }
}