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
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity
 *
 * Represents a customer order in the fulfillment system with complete
 * order lifecycle management from placement to delivery.
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_order_number", columnList = "order_number", unique = true),
    @Index(name = "idx_order_customer", columnList = "customer_id"),
    @Index(name = "idx_order_status", columnList = "status"),
    @Index(name = "idx_order_date", columnList = "order_date"),
    @Index(name = "idx_order_priority", columnList = "priority"),
    @Index(name = "idx_order_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Order number is required")
    @Size(max = 50, message = "Order number cannot exceed 50 characters")
    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Size(max = 100, message = "Customer name cannot exceed 100 characters")
    @Column(name = "customer_name", length = 100)
    private String customerName;

    @Size(max = 255, message = "Customer email cannot exceed 255 characters")
    @Column(name = "customer_email", length = 255)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    @Builder.Default
    private OrderPriority priority = OrderPriority.NORMAL;

    @NotNull(message = "Order date is required")
    @Column(name = "order_date", nullable = false)
    @Builder.Default
    private LocalDateTime orderDate = LocalDateTime.now();

    @Column(name = "required_date")
    private LocalDateTime requiredDate;

    @Column(name = "shipped_date")
    private LocalDateTime shippedDate;

    @Embedded
    private ShippingAddress shippingAddress;

    @Size(max = 100, message = "Shipping method cannot exceed 100 characters")
    @Column(name = "shipping_method", length = 100)
    private String shippingMethod;

    @Column(name = "shipping_cost", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Size(max = 50, message = "Payment method cannot exceed 50 characters")
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "subtotal_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotalAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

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

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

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
        PENDING("Pending"),
        CONFIRMED("Confirmed"),
        PROCESSING("Processing"),
        PICKING("Picking"),
        PACKED("Packed"),
        SHIPPED("Shipped"),
        DELIVERED("Delivered"),
        CANCELLED("Cancelled"),
        REFUNDED("Refunded"),
        RETURNED("Returned");

        private final String description;

        OrderStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isActive() {
            return this != CANCELLED && this != REFUNDED && this != RETURNED;
        }

        public boolean isCompleted() {
            return this == DELIVERED;
        }

        public boolean canBeCancelled() {
            return this == PENDING || this == CONFIRMED || this == PROCESSING;
        }

        public boolean canBeShipped() {
            return this == PACKED;
        }
    }

    /**
     * Order priority enumeration
     */
    public enum OrderPriority {
        LOW("Low"),
        NORMAL("Normal"),
        HIGH("High"),
        URGENT("Urgent");

        private final String description;

        OrderPriority(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Payment status enumeration
     */
    public enum PaymentStatus {
        PENDING("Pending"),
        AUTHORIZED("Authorized"),
        PAID("Paid"),
        FAILED("Failed"),
        REFUNDED("Refunded");

        private final String description;

        PaymentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Calculate total amount from order items
     */
    public void calculateTotals() {
        this.subtotalAmount = orderItems.stream()
            .map(OrderItem::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalAmount = subtotalAmount
            .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
            .add(shippingCost != null ? shippingCost : BigDecimal.ZERO)
            .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }

    /**
     * Check if order can be modified
     */
    public boolean canBeModified() {
        return status.isActive() && (status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED);
    }

    /**
     * Check if order is overdue
     */
    public boolean isOverdue() {
        return requiredDate != null &&
               LocalDateTime.now().isAfter(requiredDate) &&
               status.isActive() &&
               status != OrderStatus.DELIVERED;
    }

    /**
     * Get order age in days
     */
    public long getOrderAgeInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(orderDate, LocalDateTime.now());
    }

    /**
     * Get total quantity of all items
     */
    public int getTotalQuantity() {
        return orderItems.stream()
            .mapToInt(OrderItem::getQuantity)
            .sum();
    }

    /**
     * Get number of unique products in the order
     */
    public int getUniqueProductCount() {
        return (int) orderItems.stream()
            .map(OrderItem::getProductId)
            .distinct()
            .count();
    }

    /**
     * Check if all items are fulfilled
     */
    public boolean isFullyFulfilled() {
        return orderItems.stream()
            .allMatch(OrderItem::isFullyFulfilled);
    }

    /**
     * Get fulfillment percentage
     */
    public double getFulfillmentPercentage() {
        if (orderItems.isEmpty()) {
            return 0.0;
        }

        long fulfilledItems = orderItems.stream()
            .filter(OrderItem::isFullyFulfilled)
            .count();

        return (double) fulfilledItems / orderItems.size() * 100.0;
    }

    /**
     * Update order status and add to history
     */
    public void updateStatus(OrderStatus newStatus, String updatedBy, String notes) {
        OrderStatus oldStatus = this.status;
        this.status = newStatus;

        OrderStatusHistory history = OrderStatusHistory.builder()
            .order(this)
            .oldStatus(oldStatus)
            .newStatus(newStatus)
            .changedBy(updatedBy)
            .notes(notes)
            .build();

        this.statusHistory.add(history);
    }
}