package com.inventory.management.orderfulfillment.model;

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
 * Order Item Entity
 *
 * Represents an individual item within a customer order, tracking quantity,
 * pricing, fulfillment status, and delivery information.
 */
@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "idx_order_item_order", columnList = "order_id"),
    @Index(name = "idx_order_item_product", columnList = "product_id"),
    @Index(name = "idx_order_item_status", columnList = "status"),
    @Index(name = "idx_order_item_location", columnList = "fulfillment_location_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @Column(name = "product_name", length = 255)
    private String productName;

    @Size(max = 50, message = "Product SKU cannot exceed 50 characters")
    @Column(name = "product_sku", length = 50)
    private String productSku;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Min(value = 0, message = "Quantity fulfilled cannot be negative")
    @Column(name = "quantity_fulfilled")
    @Builder.Default
    private Integer quantityFulfilled = 0;

    @Min(value = 0, message = "Quantity shipped cannot be negative")
    @Column(name = "quantity_shipped")
    @Builder.Default
    private Integer quantityShipped = 0;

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
    private OrderItemStatus status = OrderItemStatus.PENDING;

    @Column(name = "fulfillment_location_id")
    private Long fulfillmentLocationId;

    @Size(max = 100, message = "Fulfillment location name cannot exceed 100 characters")
    @Column(name = "fulfillment_location_name", length = 100)
    private String fulfillmentLocationName;

    @Column(name = "expected_ship_date")
    private LocalDateTime expectedShipDate;

    @Column(name = "actual_ship_date")
    private LocalDateTime actualShipDate;

    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Column(name = "actual_delivery_date")
    private LocalDateTime actualDeliveryDate;

    @Size(max = 50, message = "Tracking number cannot exceed 50 characters")
    @Column(name = "tracking_number", length = 50)
    private String trackingNumber;

    @Size(max = 100, message = "Carrier name cannot exceed 100 characters")
    @Column(name = "carrier_name", length = 100)
    private String carrierName;

    @Size(max = 500, message = "Fulfillment notes cannot exceed 500 characters")
    @Column(name = "fulfillment_notes", length = 500)
    private String fulfillmentNotes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Order item status enumeration
     */
    public enum OrderItemStatus {
        PENDING("Pending"),
        CONFIRMED("Confirmed"),
        PROCESSING("Processing"),
        PICKING("Picking"),
        PACKED("Packed"),
        SHIPPED("Shipped"),
        DELIVERED("Delivered"),
        CANCELLED("Cancelled"),
        BACKORDERED("Backordered"),
        RETURNED("Returned");

        private final String description;

        OrderItemStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isActive() {
            return this != CANCELLED && this != RETURNED;
        }

        public boolean isCompleted() {
            return this == DELIVERED;
        }

        public boolean canBeShipped() {
            return this == PACKED;
        }

        public boolean canBeCancelled() {
            return this == PENDING || this == CONFIRMED || this == PROCESSING;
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
     * Calculate remaining quantity to be fulfilled
     */
    public int getRemainingQuantity() {
        return Math.max(0, quantity - quantityFulfilled);
    }

    /**
     * Check if item is fully fulfilled
     */
    public boolean isFullyFulfilled() {
        return quantityFulfilled >= quantity;
    }

    /**
     * Check if item is partially fulfilled
     */
    public boolean isPartiallyFulfilled() {
        return quantityFulfilled > 0 && quantityFulfilled < quantity;
    }

    /**
     * Check if item is fully shipped
     */
    public boolean isFullyShipped() {
        return quantityShipped >= quantity;
    }

    /**
     * Get fulfillment percentage
     */
    public double getFulfillmentPercentage() {
        if (quantity == null || quantity == 0) {
            return 0.0;
        }
        return (double) quantityFulfilled / quantity * 100.0;
    }

    /**
     * Get shipping percentage
     */
    public double getShippingPercentage() {
        if (quantity == null || quantity == 0) {
            return 0.0;
        }
        return (double) quantityShipped / quantity * 100.0;
    }

    /**
     * Check if item is overdue for shipping
     */
    public boolean isOverdueForShipping() {
        return expectedShipDate != null &&
               LocalDateTime.now().isAfter(expectedShipDate) &&
               status.isActive() &&
               status != OrderItemStatus.SHIPPED &&
               status != OrderItemStatus.DELIVERED;
    }

    /**
     * Check if item is overdue for delivery
     */
    public boolean isOverdueForDelivery() {
        return expectedDeliveryDate != null &&
               LocalDateTime.now().isAfter(expectedDeliveryDate) &&
               status.isActive() &&
               status != OrderItemStatus.DELIVERED;
    }

    /**
     * Update fulfillment quantity
     */
    public void updateFulfillmentQuantity(int additionalQuantity, String notes) {
        this.quantityFulfilled += additionalQuantity;

        // Update status based on fulfilled quantity
        if (this.quantityFulfilled >= this.quantity) {
            this.status = OrderItemStatus.PACKED;
        } else if (this.quantityFulfilled > 0) {
            this.status = OrderItemStatus.PROCESSING;
        }

        // Append to fulfillment notes
        if (notes != null && !notes.trim().isEmpty()) {
            if (this.fulfillmentNotes == null) {
                this.fulfillmentNotes = notes;
            } else {
                this.fulfillmentNotes += "; " + notes;
            }
        }
    }

    /**
     * Update shipping information
     */
    public void updateShippingInfo(String trackingNumber, String carrierName, LocalDateTime shipDate) {
        this.trackingNumber = trackingNumber;
        this.carrierName = carrierName;
        this.actualShipDate = shipDate != null ? shipDate : LocalDateTime.now();
        this.status = OrderItemStatus.SHIPPED;
    }

    /**
     * Mark as delivered
     */
    public void markAsDelivered(LocalDateTime deliveryDate) {
        this.actualDeliveryDate = deliveryDate != null ? deliveryDate : LocalDateTime.now();
        this.status = OrderItemStatus.DELIVERED;
    }

    /**
     * Get shipping delay in days (if overdue)
     */
    public Long getShippingDelayInDays() {
        if (!isOverdueForShipping()) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(expectedShipDate, LocalDateTime.now());
    }

    /**
     * Get delivery delay in days (if overdue)
     */
    public Long getDeliveryDelayInDays() {
        if (!isOverdueForDelivery()) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(expectedDeliveryDate, LocalDateTime.now());
    }

    /**
     * Check if item can be fulfilled (not cancelled and not fully fulfilled)
     */
    public boolean canBeFulfilled() {
        return status.isActive() && !isFullyFulfilled();
    }

    /**
     * Check if item can be shipped (not cancelled and not fully shipped)
     */
    public boolean canBeShipped() {
        return status.isActive() && !isFullyShipped() && isFullyFulfilled();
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