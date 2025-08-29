package com.inventory.management.productcatalog.model;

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
 * Product Entity
 *
 * Represents a product in the catalog with all necessary attributes
 * for inventory management and e-commerce operations.
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_sku", columnList = "sku", unique = true),
    @Index(name = "idx_product_name", columnList = "name"),
    @Index(name = "idx_product_category", columnList = "category_id"),
    @Index(name = "idx_product_active", columnList = "is_active"),
    @Index(name = "idx_product_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "SKU is required")
    @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 255, message = "Product name must be between 2 and 255 characters")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    @Column(name = "description", length = 2000)
    private String description;

    @NotNull(message = "Category is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotBlank(message = "Unit of measure is required")
    @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
    @Column(name = "unit_of_measure", nullable = false, length = 20)
    private String unitOfMeasure;

    @DecimalMin(value = "0.0", inclusive = false, message = "Unit cost must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 10 integer digits and 2 decimal places")
    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 10 integer digits and 2 decimal places")
    @Column(name = "selling_price", precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    @Min(value = 0, message = "Minimum stock level cannot be negative")
    @Column(name = "min_stock_level", nullable = false)
    @Builder.Default
    private Integer minStockLevel = 0;

    @Min(value = 0, message = "Maximum stock level cannot be negative")
    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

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
     * Calculate profit margin as a percentage
     */
    public BigDecimal getProfitMargin() {
        if (unitCost == null || sellingPrice == null || unitCost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal profit = sellingPrice.subtract(unitCost);
        return profit.divide(unitCost, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
    }

    /**
     * Check if the product is low on stock
     */
    public boolean isLowOnStock(int currentStock) {
        return currentStock <= minStockLevel;
    }

    /**
     * Check if the product is overstocked
     */
    public boolean isOverstocked(int currentStock) {
        return maxStockLevel != null && currentStock > maxStockLevel;
    }

    /**
     * Get the reorder quantity based on current stock
     */
    public int getReorderQuantity(int currentStock) {
        if (maxStockLevel == null) {
            return minStockLevel - currentStock + 10; // Default buffer
        }
        return maxStockLevel - currentStock;
    }

    /**
     * Validate that selling price is greater than unit cost
     */
    @PrePersist
    @PreUpdate
    public void validatePricing() {
        if (unitCost != null && sellingPrice != null &&
            sellingPrice.compareTo(unitCost) <= 0) {
            throw new IllegalArgumentException("Selling price must be greater than unit cost");
        }
    }

    /**
     * Get the full product path (Category > Product Name)
     */
    public String getFullPath() {
        return category.getFullPath() + " > " + name;
    }
}