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
 * Reorder Suggestion Entity
 *
 * Represents a generated suggestion for reordering a product.
 * These suggestions are created by the automated reordering system
 * and can be approved, rejected, or modified before execution.
 */
@Entity
@Table(name = "reorder_suggestions", indexes = {
    @Index(name = "idx_reorder_suggestion_product", columnList = "product_id"),
    @Index(name = "idx_reorder_suggestion_supplier", columnList = "supplier_id"),
    @Index(name = "idx_reorder_suggestion_status", columnList = "status"),
    @Index(name = "idx_reorder_suggestion_priority", columnList = "priority"),
    @Index(name = "idx_reorder_suggestion_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReorderSuggestion {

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

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Size(max = 255, message = "Supplier name cannot exceed 255 characters")
    @Column(name = "supplier_name", length = 255)
    private String supplierName;

    @Min(value = 1, message = "Suggested quantity must be at least 1")
    @Column(name = "suggested_quantity", nullable = false)
    private Integer suggestedQuantity;

    @DecimalMin(value = "0.0", inclusive = false, message = "Unit cost must be positive")
    @Digits(integer = 10, fraction = 2, message = "Unit cost must have at most 10 integer digits and 2 decimal places")
    @Column(name = "unit_cost", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitCost;

    @Column(name = "total_cost", precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private SuggestionStatus status = SuggestionStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    @Builder.Default
    private ReorderRule.ReorderPriority priority = ReorderRule.ReorderPriority.NORMAL;

    @Column(name = "current_stock_level")
    private Integer currentStockLevel;

    @Column(name = "reorder_point")
    private Integer reorderPoint;

    @Column(name = "projected_demand")
    private Double projectedDemand;

    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    @Size(max = 50, message = "Calculation method cannot exceed 50 characters")
    @Column(name = "calculation_method", length = 50)
    private String calculationMethod;

    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
    @Column(name = "reason", length = 1000)
    private String reason;

    @Size(max = 100, message = "Approved by cannot exceed 100 characters")
    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Size(max = 100, message = "Rejected by cannot exceed 100 characters")
    @Column(name = "rejected_by", length = 100)
    private String rejectedBy;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Size(max = 500, message = "Rejection reason cannot exceed 500 characters")
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @Size(max = 50, message = "Purchase order number cannot exceed 50 characters")
    @Column(name = "purchase_order_number", length = 50)
    private String purchaseOrderNumber;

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
     * Suggestion status enumeration
     */
    public enum SuggestionStatus {
        PENDING("Pending"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        ORDERED("Ordered"),
        CANCELLED("Cancelled"),
        EXPIRED("Expired");

        private final String description;

        SuggestionStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isActive() {
            return this == PENDING || this == APPROVED;
        }

        public boolean isFinal() {
            return this == ORDERED || this == CANCELLED || this == EXPIRED;
        }
    }

    /**
     * Calculate total cost from unit cost and quantity
     */
    public BigDecimal getTotalCost() {
        if (totalCost == null && unitCost != null && suggestedQuantity != null) {
            totalCost = unitCost.multiply(BigDecimal.valueOf(suggestedQuantity));
        }
        return totalCost;
    }

    /**
     * Check if suggestion is overdue
     */
    public boolean isOverdue() {
        return expectedDeliveryDate != null &&
               LocalDateTime.now().isAfter(expectedDeliveryDate) &&
               status.isActive();
    }

    /**
     * Get days until expected delivery
     */
    public Long getDaysUntilDelivery() {
        if (expectedDeliveryDate == null) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), expectedDeliveryDate);
    }

    /**
     * Check if suggestion can be approved
     */
    public boolean canBeApproved() {
        return status == SuggestionStatus.PENDING && !isOverdue();
    }

    /**
     * Check if suggestion can be rejected
     */
    public boolean canBeRejected() {
        return status == SuggestionStatus.PENDING;
    }

    /**
     * Approve the suggestion
     */
    public void approve(String approvedBy) {
        if (!canBeApproved()) {
            throw new IllegalStateException("Suggestion cannot be approved");
        }
        this.status = SuggestionStatus.APPROVED;
        this.approvedBy = approvedBy;
        this.approvedAt = LocalDateTime.now();
    }

    /**
     * Reject the suggestion
     */
    public void reject(String rejectedBy, String reason) {
        if (!canBeRejected()) {
            throw new IllegalStateException("Suggestion cannot be rejected");
        }
        this.status = SuggestionStatus.REJECTED;
        this.rejectedBy = rejectedBy;
        this.rejectedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }

    /**
     * Mark as ordered
     */
    public void markAsOrdered(Long purchaseOrderId, String purchaseOrderNumber) {
        if (status != SuggestionStatus.APPROVED) {
            throw new IllegalStateException("Only approved suggestions can be marked as ordered");
        }
        this.status = SuggestionStatus.ORDERED;
        this.purchaseOrderId = purchaseOrderId;
        this.purchaseOrderNumber = purchaseOrderNumber;
    }

    /**
     * Calculate stock coverage days
     */
    public double getStockCoverageDays() {
        if (projectedDemand == null || projectedDemand <= 0) {
            return Double.MAX_VALUE;
        }
        return (double) suggestedQuantity / projectedDemand;
    }

    /**
     * Get urgency level based on current stock vs reorder point
     */
    public String getUrgencyLevel() {
        if (currentStockLevel == null || reorderPoint == null) {
            return "UNKNOWN";
        }

        int shortage = reorderPoint - currentStockLevel;
        if (shortage >= suggestedQuantity) {
            return "CRITICAL";
        } else if (shortage > 0) {
            return "HIGH";
        } else if (currentStockLevel <= reorderPoint * 1.2) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    /**
     * Get suggestion age in days
     */
    public long getSuggestionAgeInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(createdAt, LocalDateTime.now());
    }

    /**
     * Check if suggestion is expired
     */
    public boolean isExpired() {
        // Consider expired if pending for more than 30 days
        return status == SuggestionStatus.PENDING && getSuggestionAgeInDays() > 30;
    }

    /**
     * Pre-persist callback to calculate total cost
     */
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (totalCost == null && unitCost != null && suggestedQuantity != null) {
            totalCost = unitCost.multiply(BigDecimal.valueOf(suggestedQuantity));
        }
    }
}