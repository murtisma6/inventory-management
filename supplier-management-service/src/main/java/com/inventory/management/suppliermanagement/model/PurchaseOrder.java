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
import java.util.ArrayList;
import java.util.List;

/**
 * Purchase Order Entity
 *
 * Represents a purchase order placed with a supplier for procurement of goods.
 * Tracks order details, status, and fulfillment information.
 */
@Entity
@Table(name = "purchase_orders", indexes = {
    @Index(name = "idx_po_supplier", columnList = "supplier_id"),
    @Index(name = "idx_po_number", columnList = "order_number", unique = true),
    @Index(name = "idx_po_status", columnList = "status"),
    @Index(name = "idx_po_date", columnList = "order_date"),
    @Index(name = "idx_po_due", columnList = "expected_delivery_date"),
    @Index(name = "idx_po_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Order number is required")
    @Size(max = 50, message = "Order number cannot exceed 50 characters")
    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.DRAFT;

    @Column(name = "order_date", nullable = false)
    @Builder.Default
    private LocalDateTime orderDate = LocalDateTime.now();

    @Future(message = "Expected delivery date must be in the future")
    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Column(name = "actual_delivery_date")
    private LocalDateTime actualDeliveryDate;

    @Size(max = 500, message = "Shipping address cannot exceed 500 characters")
    @Column(name = "shipping_address", length = 500)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_terms")
    private Supplier.PaymentTerms paymentTerms;

    @Size(max = 100, message = "Payment method cannot exceed 100 characters")
    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    @Column(name = "subtotal_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotalAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "shipping_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal shippingAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Column(name = "notes", length = 1000)
    private String notes;

    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Size(max = 100, message = "Approved by cannot exceed 100 characters")
    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PurchaseOrderItem> orderItems = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Order status enumeration
     */
    public enum OrderStatus {
        DRAFT("Draft"),
        PENDING_APPROVAL("Pending Approval"),
        APPROVED("Approved"),
        ORDERED("Ordered"),
        PARTIALLY_RECEIVED("Partially Received"),
        RECEIVED("Received"),
        CANCELLED("Cancelled"),
        REJECTED("Rejected");

        private final String description;

        OrderStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isEditable() {
            return this == DRAFT || this == PENDING_APPROVAL;
        }

        public boolean isActive() {
            return this != CANCELLED && this != REJECTED;
        }

        public boolean isCompleted() {
            return this == RECEIVED;
        }
    }

    /**
     * Calculate total amount from order items
     */
    public void calculateTotals() {
        this.subtotalAmount = orderItems.stream()
            .map(PurchaseOrderItem::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalAmount = subtotalAmount
            .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
            .add(shippingAmount != null ? shippingAmount : BigDecimal.ZERO)
            .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }

    /**
     * Check if order can be modified
     */
    public boolean canBeModified() {
        return status.isEditable() && isActive;
    }

    /**
     * Check if order is overdue
     */
    public boolean isOverdue() {
        return expectedDeliveryDate != null &&
               LocalDateTime.now().isAfter(expectedDeliveryDate) &&
               status != OrderStatus.RECEIVED &&
               status != OrderStatus.CANCELLED;
    }

    /**
     * Get order age in days
     */
    public long getOrderAgeInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(orderDate, LocalDateTime.now());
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
     * Check if order meets supplier's minimum order value
     */
    public boolean meetsMinimumOrderValue() {
        return supplier == null || supplier.meetsMinimumOrderValue(totalAmount);
    }

    /**
     * Get total quantity of all items
     */
    public int getTotalQuantity() {
        return orderItems.stream()
            .mapToInt(PurchaseOrderItem::getQuantity)
            .sum();
    }

    /**
     * Get number of unique products in the order
     */
    public int getUniqueProductCount() {
        return (int) orderItems.stream()
            .map(PurchaseOrderItem::getProductId)
            .distinct()
            .count();
    }

    /**
     * Check if all items have been received
     */
    public boolean isFullyReceived() {
        return orderItems.stream()
            .allMatch(item -> item.getQuantityReceived() >= item.getQuantity());
    }

    /**
     * Get received percentage
     */
    public double getReceivedPercentage() {
        if (orderItems.isEmpty()) {
            return 0.0;
        }

        double totalOrdered = orderItems.stream()
            .mapToDouble(item -> item.getQuantity())
            .sum();

        double totalReceived = orderItems.stream()
            .mapToDouble(item -> item.getQuantityReceived())
            .sum();

        return totalOrdered > 0 ? (totalReceived / totalOrdered) * 100.0 : 0.0;
    }
}