package com.inventory.management.inventorytracking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stock Movement Entity
 *
 * Represents a movement of inventory (stock in, stock out, adjustments).
 * Provides audit trail for all inventory changes.
 */
@Entity
@Table(name = "stock_movements", indexes = {
    @Index(name = "idx_movement_product", columnList = "product_id"),
    @Index(name = "idx_movement_location", columnList = "location_id"),
    @Index(name = "idx_movement_type", columnList = "movement_type"),
    @Index(name = "idx_movement_reference", columnList = "reference_number"),
    @Index(name = "idx_movement_date", columnList = "movement_date"),
    @Index(name = "idx_movement_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false)
    private MovementType movementType;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be positive")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "total_value", precision = 12, scale = 2)
    private BigDecimal totalValue;

    @Size(max = 50, message = "Reference number cannot exceed 50 characters")
    @Column(name = "reference_number", length = 50)
    private String referenceNumber;

    @Size(max = 20, message = "Reference type cannot exceed 20 characters")
    @Column(name = "reference_type", length = 20)
    private String referenceType;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @Size(max = 100, message = "Performed by cannot exceed 100 characters")
    @Column(name = "performed_by", length = 100)
    private String performedBy;

    @Column(name = "movement_date", nullable = false)
    @Builder.Default
    private LocalDateTime movementDate = LocalDateTime.now();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Movement types
     */
    public enum MovementType {
        STOCK_IN("Stock In", 1),
        STOCK_OUT("Stock Out", -1),
        ADJUSTMENT("Adjustment", 0),
        TRANSFER_IN("Transfer In", 1),
        TRANSFER_OUT("Transfer Out", -1),
        RETURN("Return", 1),
        DAMAGE("Damage", -1),
        RESERVATION("Reservation", 0),
        RELEASE_RESERVATION("Release Reservation", 0);

        private final String description;
        private final int quantityMultiplier;

        MovementType(String description, int quantityMultiplier) {
            this.description = description;
            this.quantityMultiplier = quantityMultiplier;
        }

        public String getDescription() {
            return description;
        }

        public int getQuantityMultiplier() {
            return quantityMultiplier;
        }

        public boolean isStockIncreasing() {
            return quantityMultiplier > 0;
        }

        public boolean isStockDecreasing() {
            return quantityMultiplier < 0;
        }

        public boolean isAdjustment() {
            return quantityMultiplier == 0;
        }
    }

    /**
     * Calculate total value if not set
     */
    public BigDecimal getTotalValue() {
        if (totalValue == null && unitCost != null && quantity != null) {
            return unitCost.multiply(BigDecimal.valueOf(quantity));
        }
        return totalValue;
    }

    /**
     * Get the effective quantity change based on movement type
     */
    public int getEffectiveQuantityChange() {
        return quantity * movementType.getQuantityMultiplier();
    }

    /**
     * Check if this movement affects available stock
     */
    public boolean affectsAvailableStock() {
        return movementType != MovementType.RESERVATION &&
               movementType != MovementType.RELEASE_RESERVATION;
    }

    /**
     * Check if this movement affects reserved stock
     */
    public boolean affectsReservedStock() {
        return movementType == MovementType.RESERVATION ||
               movementType == MovementType.RELEASE_RESERVATION;
    }

    /**
     * Get movement description for display
     */
    public String getMovementDescription() {
        StringBuilder description = new StringBuilder();
        description.append(movementType.getDescription());

        if (referenceNumber != null && !referenceNumber.isEmpty()) {
            description.append(" (").append(referenceType).append(": ").append(referenceNumber).append(")");
        }

        if (notes != null && !notes.isEmpty()) {
            description.append(" - ").append(notes);
        }

        return description.toString();
    }

    /**
     * Pre-persist callback to calculate total value
     */
    @PrePersist
    public void prePersist() {
        if (totalValue == null && unitCost != null && quantity != null) {
            totalValue = unitCost.multiply(BigDecimal.valueOf(quantity));
        }
    }
}