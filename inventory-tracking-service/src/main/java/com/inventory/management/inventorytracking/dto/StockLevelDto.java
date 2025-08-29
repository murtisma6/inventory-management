package com.inventory.management.inventorytracking.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stock Level Data Transfer Object
 *
 * Used for API requests and responses related to stock level operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockLevelDto {

    private Long id;
    private Long productId;
    private String productName;
    private String productSku;

    private Long locationId;
    private String locationName;

    @Min(value = 0, message = "Quantity on hand cannot be negative")
    private Integer quantityOnHand;

    @Min(value = 0, message = "Quantity reserved cannot be negative")
    private Integer quantityReserved;

    @Min(value = 0, message = "Quantity available cannot be negative")
    private Integer quantityAvailable;

    private BigDecimal unitCost;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private BigDecimal totalValue;
    private BigDecimal availableValue;
    private Boolean isLowStock;
    private Boolean isStockAvailable;

    /**
     * DTO for updating stock levels
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateStockLevelDto {

        @Min(value = 0, message = "Quantity on hand cannot be negative")
        private Integer quantityOnHand;

        @Min(value = 0, message = "Quantity reserved cannot be negative")
        private Integer quantityReserved;

        private BigDecimal unitCost;
    }

    /**
     * DTO for stock adjustments
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockAdjustmentDto {

        private Long productId;
        private Long locationId;

        @Min(value = 1, message = "Adjustment quantity must be positive")
        private Integer quantity;

        private BigDecimal unitCost;

        private String reason;
        private String performedBy;
    }

    /**
     * DTO for stock reservations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockReservationDto {

        private Long productId;
        private Long locationId;

        @Min(value = 1, message = "Reservation quantity must be positive")
        private Integer quantity;

        private String referenceNumber;
        private String referenceType;
        private String performedBy;
    }

    /**
     * Summary DTO for stock levels
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockLevelSummaryDto {
        private Long productId;
        private String productName;
        private String productSku;
        private Long locationId;
        private String locationName;
        private Integer quantityOnHand;
        private Integer quantityAvailable;
        private BigDecimal totalValue;
        private Boolean isLowStock;
    }
}