package com.inventory.management.automatedreordering.model;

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
 * Reorder Rule Entity
 *
 * Defines the rules and parameters for automated reordering of products.
 * Each product can have its own reorder rule with specific thresholds,
 * quantities, and supplier preferences.
 */
@Entity
@Table(name = "reorder_rules", indexes = {
    @Index(name = "idx_reorder_rule_product", columnList = "product_id"),
    @Index(name = "idx_reorder_rule_supplier", columnList = "preferred_supplier_id"),
    @Index(name = "idx_reorder_rule_active", columnList = "is_active"),
    @Index(name = "idx_reorder_rule_priority", columnList = "priority")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReorderRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @Column(name = "product_name", length = 255)
    private String productName;

    @Size(max = 50, message = "Product SKU cannot exceed 50 characters")
    @Column(name = "product_sku", length = 50)
    private String productSku;

    @Column(name = "preferred_supplier_id")
    private Long preferredSupplierId;

    @Size(max = 255, message = "Supplier name cannot exceed 255 characters")
    @Column(name = "preferred_supplier_name", length = 255)
    private String preferredSupplierName;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_method")
    @Builder.Default
    private CalculationMethod calculationMethod = CalculationMethod.FIXED_REORDER_POINT;

    @Min(value = 0, message = "Reorder point cannot be negative")
    @Column(name = "reorder_point", nullable = false)
    @Builder.Default
    private Integer reorderPoint = 0;

    @Min(value = 0, message = "Safety stock cannot be negative")
    @Column(name = "safety_stock")
    @Builder.Default
    private Integer safetyStock = 0;

    @Min(value = 1, message = "Reorder quantity must be at least 1")
    @Column(name = "reorder_quantity", nullable = false)
    @Builder.Default
    private Integer reorderQuantity = 1;

    @Min(value = 0, message = "Maximum stock level cannot be negative")
    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

    @Min(value = 0, message = "Lead time cannot be negative")
    @Column(name = "lead_time_days")
    @Builder.Default
    private Integer leadTimeDays = 0;

    @DecimalMin(value = "0.0", inclusive = true, message = "Service level cannot be negative")
    @DecimalMax(value = "1.0", inclusive = true, message = "Service level cannot exceed 1.0")
    @Column(name = "service_level_target", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal serviceLevelTarget = BigDecimal.valueOf(0.95);

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    @Builder.Default
    private ReorderPriority priority = ReorderPriority.NORMAL;

    @Builder.Default
    @Column(name = "auto_approve", nullable = false)
    private Boolean autoApprove = false;

    @DecimalMin(value = "0.0", inclusive = true, message = "Auto approve threshold cannot be negative")
    @Column(name = "auto_approve_threshold", precision = 10, scale = 2)
    private BigDecimal autoApproveThreshold;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Size(max = 100, message = "Updated by cannot exceed 100 characters")
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Calculation method enumeration
     */
    public enum CalculationMethod {
        FIXED_REORDER_POINT("Fixed Reorder Point"),
        DEMAND_BASED("Demand Based"),
        EOQ("Economic Order Quantity"),
        SEASONAL("Seasonal Adjustment"),
        MACHINE_LEARNING("Machine Learning");

        private final String description;

        CalculationMethod(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Reorder priority enumeration
     */
    public enum ReorderPriority {
        LOW("Low"),
        NORMAL("Normal"),
        HIGH("High"),
        CRITICAL("Critical"),
        EMERGENCY("Emergency");

        private final String description;

        ReorderPriority(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public int getPriorityValue() {
            return switch (this) {
                case EMERGENCY -> 5;
                case CRITICAL -> 4;
                case HIGH -> 3;
                case NORMAL -> 2;
                case LOW -> 1;
            };
        }
    }

    /**
     * Check if current stock level requires reordering
     */
    public boolean needsReordering(int currentStock) {
        return currentStock <= reorderPoint;
    }

    /**
     * Calculate optimal reorder quantity based on current stock
     */
    public int calculateReorderQuantity(int currentStock) {
        if (maxStockLevel != null) {
            return Math.max(reorderQuantity, maxStockLevel - currentStock);
        }
        return reorderQuantity;
    }

    /**
     * Get the effective reorder point including safety stock
     */
    public int getEffectiveReorderPoint() {
        return reorderPoint + safetyStock;
    }

    /**
     * Check if the reorder can be auto-approved
     */
    public boolean canAutoApprove(BigDecimal orderValue) {
        if (!autoApprove) {
            return false;
        }

        if (autoApproveThreshold == null) {
            return true;
        }

        return orderValue.compareTo(autoApproveThreshold) <= 0;
    }

    /**
     * Calculate days of supply for current stock level
     */
    public double calculateDaysOfSupply(int currentStock, double averageDailyDemand) {
        if (averageDailyDemand <= 0) {
            return Double.MAX_VALUE;
        }
        return (double) currentStock / averageDailyDemand;
    }

    /**
     * Get reorder urgency based on current stock and demand
     */
    public ReorderPriority getReorderUrgency(int currentStock, double averageDailyDemand) {
        double daysOfSupply = calculateDaysOfSupply(currentStock, averageDailyDemand);

        if (daysOfSupply <= 1) {
            return ReorderPriority.EMERGENCY;
        } else if (daysOfSupply <= 3) {
            return ReorderPriority.CRITICAL;
        } else if (daysOfSupply <= 7) {
            return ReorderPriority.HIGH;
        } else if (daysOfSupply <= 14) {
            return ReorderPriority.NORMAL;
        } else {
            return ReorderPriority.LOW;
        }
    }

    /**
     * Validate reorder rule data
     */
    @PrePersist
    @PreUpdate
    public void validate() {
        if (reorderPoint < 0) {
            throw new IllegalArgumentException("Reorder point cannot be negative");
        }

        if (safetyStock < 0) {
            throw new IllegalArgumentException("Safety stock cannot be negative");
        }

        if (reorderQuantity <= 0) {
            throw new IllegalArgumentException("Reorder quantity must be positive");
        }

        if (maxStockLevel != null && maxStockLevel <= reorderPoint) {
            throw new IllegalArgumentException("Maximum stock level must be greater than reorder point");
        }

        if (leadTimeDays < 0) {
            throw new IllegalArgumentException("Lead time cannot be negative");
        }

        if (serviceLevelTarget != null &&
            (serviceLevelTarget.compareTo(BigDecimal.ZERO) < 0 ||
             serviceLevelTarget.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Service level target must be between 0.0 and 1.0");
        }
    }
}