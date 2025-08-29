package com.inventory.management.suppliermanagement.dto;

import com.inventory.management.suppliermanagement.model.PurchaseOrderItem;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase Order Item Data Transfer Object
 *
 * Used for API requests and responses related to purchase order item operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderItemDto {

    private Long id;
    private Long purchaseOrderId;

    private Long productId;
    private String productName;
    private String productSku;

    @Size(max = 100, message = "Supplier SKU cannot exceed 100 characters")
    private String supplierSku;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @Min(value = 0, message = "Quantity received cannot be negative")
    private Integer quantityReceived;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be positive")
    @Digits(integer = 10, fraction = 2, message = "Unit price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
    private String unitOfMeasure;

    private PurchaseOrderItem.ItemStatus status;
    private String statusDescription;

    private LocalDateTime expectedDeliveryDate;
    private LocalDateTime actualDeliveryDate;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private Integer remainingQuantity;
    private Boolean isFullyReceived;
    private Boolean isPartiallyReceived;
    private Boolean isOverdue;
    private Double receivedPercentage;
    private Long deliveryDelayInDays;
    private Boolean canReceiveItems;
    private Long itemAgeInDays;

    /**
     * DTO for creating purchase order items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreatePurchaseOrderItemDto {

        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be positive")
        @Digits(integer = 10, fraction = 2, message = "Unit price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal unitPrice;

        @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
        private String unitOfMeasure;

        private LocalDateTime expectedDeliveryDate;

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;
    }

    /**
     * DTO for updating purchase order items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdatePurchaseOrderItemDto {

        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be positive")
        @Digits(integer = 10, fraction = 2, message = "Unit price must have at most 10 integer digits and 2 decimal places")
        private BigDecimal unitPrice;

        @Size(max = 20, message = "Unit of measure cannot exceed 20 characters")
        private String unitOfMeasure;

        private LocalDateTime expectedDeliveryDate;

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;
    }

    /**
     * DTO for receiving purchase order items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReceivePurchaseOrderItemDto {

        @NotNull(message = "Purchase order item ID is required")
        private Long purchaseOrderItemId;

        @NotNull(message = "Quantity received is required")
        @Min(value = 1, message = "Quantity received must be at least 1")
        private Integer quantityReceived;

        @Size(max = 500, message = "Receiving notes cannot exceed 500 characters")
        private String receivingNotes;
    }

    /**
     * Summary DTO for purchase order item lists
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseOrderItemSummaryDto {
        private Long id;
        private Long productId;
        private String productName;
        private String productSku;
        private Integer quantity;
        private Integer quantityReceived;
        private BigDecimal unitPrice;
        private BigDecimal totalAmount;
        private PurchaseOrderItem.ItemStatus status;
        private Boolean isOverdue;
        private Double receivedPercentage;
    }
}