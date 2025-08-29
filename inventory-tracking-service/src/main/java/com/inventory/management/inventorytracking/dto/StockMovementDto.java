package com.inventory.management.inventorytracking.dto;

import com.inventory.management.inventorytracking.model.StockMovement;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stock Movement Data Transfer Object
 *
 * Used for API requests and responses related to stock movement operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementDto {

    private Long id;
    private Long productId;
    private String productName;
    private String productSku;

    private Long locationId;
    private String locationName;

    @NotNull(message = "Movement type is required")
    private StockMovement.MovementType movementType;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be positive")
    private Integer quantity;

    private BigDecimal unitCost;
    private BigDecimal totalValue;

    private String referenceNumber;
    private String referenceType;
    private String notes;
    private String performedBy;

    private LocalDateTime movementDate;
    private LocalDateTime createdAt;

    // Computed fields
    private Integer effectiveQuantityChange;
    private String movementDescription;
    private Boolean affectsAvailableStock;
    private Boolean affectsReservedStock;

    /**
     * DTO for creating stock movements
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateStockMovementDto {

        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "Location ID is required")
        private Long locationId;

        @NotNull(message = "Movement type is required")
        private StockMovement.MovementType movementType;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be positive")
        private Integer quantity;

        private BigDecimal unitCost;

        private String referenceNumber;
        private String referenceType;
        private String notes;
        private String performedBy;
    }

    /**
     * DTO for stock transfer between locations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockTransferDto {

        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "From location ID is required")
        private Long fromLocationId;

        @NotNull(message = "To location ID is required")
        private Long toLocationId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be positive")
        private Integer quantity;

        private String referenceNumber;
        private String notes;
        private String performedBy;
    }

    /**
     * DTO for bulk stock adjustments
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkStockAdjustmentDto {

        @NotNull(message = "Location ID is required")
        private Long locationId;

        private String adjustmentReason;
        private String performedBy;

        // Map of productId -> adjustment quantity
        private java.util.Map<Long, Integer> productAdjustments;
    }

    /**
     * Summary DTO for stock movements
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockMovementSummaryDto {
        private Long id;
        private Long productId;
        private String productName;
        private String productSku;
        private Long locationId;
        private String locationName;
        private StockMovement.MovementType movementType;
        private Integer quantity;
        private BigDecimal totalValue;
        private String referenceNumber;
        private LocalDateTime movementDate;
        private String movementDescription;
    }

    /**
     * DTO for stock movement statistics
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockMovementStatsDto {
        private Long totalMovements;
        private BigDecimal totalValueIn;
        private BigDecimal totalValueOut;
        private Integer netQuantityChange;
        private java.util.Map<StockMovement.MovementType, Long> movementsByType;
        private java.util.Map<String, Long> movementsByReferenceType;
    }
}