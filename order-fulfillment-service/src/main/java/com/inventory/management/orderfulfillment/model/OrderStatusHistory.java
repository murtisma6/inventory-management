package com.inventory.management.orderfulfillment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Order Status History Entity
 *
 * Tracks all status changes for orders to maintain an audit trail
 * of order lifecycle events and changes.
 */
@Entity
@Table(name = "order_status_history", indexes = {
    @Index(name = "idx_status_history_order", columnList = "order_id"),
    @Index(name = "idx_status_history_changed", columnList = "changed_at"),
    @Index(name = "idx_status_history_changed_by", columnList = "changed_by")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    private Order.OrderStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private Order.OrderStatus newStatus;

    @Size(max = 100, message = "Changed by cannot exceed 100 characters")
    @Column(name = "changed_by", length = 100)
    private String changedBy;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @CreationTimestamp
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    /**
     * Get status change description
     */
    public String getStatusChangeDescription() {
        StringBuilder description = new StringBuilder();

        if (oldStatus != null) {
            description.append("Changed from ").append(oldStatus.getDescription());
        } else {
            description.append("Initial status set to ");
        }

        description.append(" to ").append(newStatus.getDescription());

        if (changedBy != null) {
            description.append(" by ").append(changedBy);
        }

        return description.toString();
    }

    /**
     * Check if this is the initial status (no old status)
     */
    public boolean isInitialStatus() {
        return oldStatus == null;
    }

    /**
     * Check if this represents a status change
     */
    public boolean isStatusChange() {
        return oldStatus != null && !oldStatus.equals(newStatus);
    }

    /**
     * Get the time elapsed since the status change
     */
    public long getTimeElapsedInMinutes() {
        return java.time.temporal.ChronoUnit.MINUTES.between(changedAt, LocalDateTime.now());
    }

    /**
     * Get the time elapsed since the status change in hours
     */
    public long getTimeElapsedInHours() {
        return java.time.temporal.ChronoUnit.HOURS.between(changedAt, LocalDateTime.now());
    }

    /**
     * Check if the status change was recent (within last hour)
     */
    public boolean isRecentChange() {
        return getTimeElapsedInHours() < 1;
    }

    /**
     * Get formatted timestamp for display
     */
    public String getFormattedTimestamp() {
        return changedAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Get a summary of the status change for logging
     */
    public String getChangeSummary() {
        return String.format("Order %s: %s (by %s at %s)",
            order != null ? order.getOrderNumber() : "Unknown",
            getStatusChangeDescription(),
            changedBy != null ? changedBy : "System",
            getFormattedTimestamp());
    }
}