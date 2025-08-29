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
 * Purchase Order Item Entity
 *
 * Represents an individual item within a purchase order, tracking quantity,
 * pricing, and fulfillment status for each product.
 */
@Entity
@Table(name = "purchase_order_items", indexes = {
    @Index(name = "idx_poi_order", columnList = "purchase_order_id"),
    @Index(name = "idx_poi_product", columnList = "product_id"),
    @Index(name = "idx_poi_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @Column(name = "product_name", length = 255)
    private String productName;

    @Size(max = 50, message = "Product SKU cannot exceed 50 characters")
    @Column(name = "product_sku", length = 50)
    private String productSku;

    @Size(max = 100, message = "Supplier SKU cannot exceed 100 characters")
    @Column(name = "supplier_sku", length = 100)
    private String supplierSku;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Min(value = 0, message = "Quantity received cannot be negative")
    @Column(name = "quantity_received")
    @Builder.Default
    private Integer quantityReceived = 0;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be positive")
    @Digits(integer = 10, fraction = 2, message = "Unit price must have at most 10 integer digits and 2 decimal places")
    @Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
    @Column(name = "unit_of_measure", length = 20)
    private String unitOfMeasure;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private ItemStatus status = ItemStatus.PENDING;

    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Column(name = "actual_delivery_date")
    private LocalDateTime actualDeliveryDate;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Item status enumeration
     */
    public enum ItemStatus {
        PENDING("Pending"),
        PARTIALLY_RECEIVED("Partially Received"),
        RECEIVED("Received"),
        CANCELLED("Cancelled"),
        BACKORDERED("Backordered");

        private final String description;

        ItemStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isActive() {
            return this != CANCELLED;
        }

        public boolean isCompleted() {
            return this == RECEIVED;
        }
    }

    /**
     * Calculate total amount for this item
     */
    public BigDecimal getTotalAmount() {
        if (totalAmount == null && unitPrice != null && quantity != null) {
            totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return totalAmount;
    }

    /**
     * Calculate remaining quantity to be received
     */
    public int getRemainingQuantity() {
        return Math.max(0, quantity - quantityReceived);
    }

    /**
     * Check if item is fully received
     */
    public boolean isFullyReceived() {
        return quantityReceived >= quantity;
    }

    /**
     * Check if item is partially received
     */
    public boolean isPartiallyReceived() {
        return quantityReceived > 0 && quantityReceived < quantity;
    }

    /**
     * Check if item is overdue
     */
    public boolean isOverdue() {
        return expectedDeliveryDate != null &&
               LocalDateTime.now().isAfter(expectedDeliveryDate) &&
               !isFullyReceived() &&
               status != ItemStatus.CANCELLED;
    }

    /**
     * Get received percentage
     */
    public double getReceivedPercentage() {
        if (quantity == null || quantity == 0) {
            return 0.0;
        }
        return (double) quantityReceived / quantity * 100.0;
    }

    /**
     * Update received quantity
     */
    public void updateReceivedQuantity(int additionalQuantity) {
        this.quantityReceived += additionalQuantity;

        // Update status based on received quantity
        if (this.quantityReceived >= this.quantity) {
            this.status = ItemStatus.RECEIVED;
            this.actualDeliveryDate = LocalDateTime.now();
        } else if (this.quantityReceived > 0) {
            this.status = ItemStatus.PARTIALLY_RECEIVED;
        }

        // Recalculate total amount if needed
        this.totalAmount = null; // Will be recalculated by getter
    }

    /**
     * Get delivery delay in days (if overdue)
     */
    public Long getDeliveryDelayInDays() {
        if (!isOverdue()) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(expectedDeliveryDate, LocalDateTime.now());
    }

    /**
     * Check if item can be received (not cancelled and not fully received)
     */
    public boolean canReceiveItems() {
        return status.isActive() && !isFullyReceived();
    }

    /**
     * Get item age in days
     */
    public long getItemAgeInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(createdAt, LocalDateTime.now());
    }

    /**
     * Pre-persist callback to calculate total amount
     */
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (totalAmount == null && unitPrice != null && quantity != null) {
            totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}