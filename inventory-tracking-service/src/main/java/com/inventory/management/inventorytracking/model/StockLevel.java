package com.inventory.management.inventorytracking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stock Level Entity
 *
 * Represents the inventory level of a specific product at a specific location.
 * Tracks current stock, reserved quantities, and provides calculated fields.
 */
@Entity
@Table(name = "stock_levels", indexes = {
    @Index(name = "idx_stock_product", columnList = "product_id"),
    @Index(name = "idx_stock_location", columnList = "location_id"),
    @Index(name = "idx_stock_product_location", columnList = "product_id, location_id", unique = true),
    @Index(name = "idx_stock_available", columnList = "quantity_available"),
    @Index(name = "idx_stock_updated", columnList = "last_updated")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @Min(value = 0, message = "Quantity on hand cannot be negative")
    @Column(name = "quantity_on_hand", nullable = false)
    @Builder.Default
    private Integer quantityOnHand = 0;

    @Min(value = 0, message = "Quantity reserved cannot be negative")
    @Column(name = "quantity_reserved", nullable = false)
    @Builder.Default
    private Integer quantityReserved = 0;

    @Min(value = 0, message = "Quantity available cannot be negative")
    @Column(name = "quantity_available", nullable = false)
    @Builder.Default
    private Integer quantityAvailable = 0;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "last_updated", nullable = false)
    @Builder.Default
    private LocalDateTime lastUpdated = LocalDateTime.now();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Calculate available quantity (on hand minus reserved)
     */
    public Integer getQuantityAvailable() {
        if (quantityAvailable == null) {
            return Math.max(0, quantityOnHand - quantityReserved);
        }
        return quantityAvailable;
    }

    /**
     * Update available quantity when quantities change
     */
    public void updateAvailableQuantity() {
        this.quantityAvailable = Math.max(0, quantityOnHand - quantityReserved);
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Check if stock is low (below a threshold)
     */
    public boolean isLowStock(int threshold) {
        return getQuantityAvailable() <= threshold;
    }

    /**
     * Check if stock is available
     */
    public boolean isStockAvailable() {
        return getQuantityAvailable() > 0;
    }

    /**
     * Check if stock is available for a specific quantity
     */
    public boolean isStockAvailable(int requiredQuantity) {
        return getQuantityAvailable() >= requiredQuantity;
    }

    /**
     * Reserve stock for an order
     */
    public boolean reserveStock(int quantity) {
        if (isStockAvailable(quantity)) {
            this.quantityReserved += quantity;
            updateAvailableQuantity();
            return true;
        }
        return false;
    }

    /**
     * Release reserved stock
     */
    public void releaseReservedStock(int quantity) {
        this.quantityReserved = Math.max(0, this.quantityReserved - quantity);
        updateAvailableQuantity();
    }

    /**
     * Adjust stock level (positive for stock in, negative for stock out)
     */
    public void adjustStock(int quantity) {
        this.quantityOnHand += quantity;
        updateAvailableQuantity();
    }

    /**
     * Get total value of stock at current cost
     */
    public BigDecimal getTotalValue() {
        if (unitCost == null || quantityOnHand == null) {
            return BigDecimal.ZERO;
        }
        return unitCost.multiply(BigDecimal.valueOf(quantityOnHand));
    }

    /**
     * Get available value (available stock at current cost)
     */
    public BigDecimal getAvailableValue() {
        if (unitCost == null || quantityAvailable == null) {
            return BigDecimal.ZERO;
        }
        return unitCost.multiply(BigDecimal.valueOf(quantityAvailable));
    }

    /**
     * Calculate stock turnover ratio (if sales data available)
     * This would typically be calculated with sales data from another service
     */
    public double getStockTurnoverRatio(int totalSold) {
        if (quantityOnHand == null || quantityOnHand == 0) {
            return 0.0;
        }
        return (double) totalSold / quantityOnHand;
    }

    /**
     * Pre-persist callback to ensure available quantity is calculated
     */
    @PrePersist
    @PreUpdate
    public void prePersist() {
        updateAvailableQuantity();
    }
}