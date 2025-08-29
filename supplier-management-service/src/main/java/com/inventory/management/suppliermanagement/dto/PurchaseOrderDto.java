package com.inventory.management.suppliermanagement.dto;

import com.inventory.management.suppliermanagement.model.PurchaseOrder;
import com.inventory.management.suppliermanagement.model.Supplier;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Purchase Order Data Transfer Object
 *
 * Used for API requests and responses related to purchase order operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderDto {

    private Long id;

    @NotBlank(message = "Order number is required")
    @Size(max = 50, message = "Order number cannot exceed 50 characters")
    private String orderNumber;

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;
    private String supplierName;

    @NotNull(message = "Order status is required")
    private PurchaseOrder.OrderStatus status;
    private String statusDescription;

    @NotNull(message = "Order date is required")
    private LocalDateTime orderDate;

    @Future(message = "Expected delivery date must be in the future")
    private LocalDateTime expectedDeliveryDate;

    private LocalDateTime actualDeliveryDate;

    @Size(max = 500, message = "Shipping address cannot exceed 500 characters")
    private String shippingAddress;

    private Supplier.PaymentTerms paymentTerms;
    private String paymentTermsDescription;

    @Size(max = 100, message = "Payment method cannot exceed 100 characters")
    private String paymentMethod;

    private BigDecimal subtotalAmount;
    private BigDecimal taxAmount;
    private BigDecimal shippingAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    private String createdBy;

    @Size(max = 100, message = "Approved by cannot exceed 100 characters")
    private String approvedBy;

    private LocalDateTime approvedAt;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private Boolean canBeModified;
    private Boolean isOverdue;
    private Long orderAgeInDays;
    private Long deliveryDelayInDays;
    private Boolean meetsMinimumOrderValue;
    private Integer totalQuantity;
    private Integer uniqueProductCount;
    private Boolean isFullyReceived;
    private Double receivedPercentage;

    private List<PurchaseOrderItemDto> orderItems;

    /**
     * DTO for creating new purchase orders
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreatePurchaseOrderDto {

        @NotNull(message = "Supplier ID is required")
        private Long supplierId;

        @Future(message = "Expected delivery date must be in the future")
        private LocalDateTime expectedDeliveryDate;

        @Size(max = 500, message = "Shipping address cannot exceed 500 characters")
        private String shippingAddress;

        private Supplier.PaymentTerms paymentTerms;

        @Size(max = 100, message = "Payment method cannot exceed 100 characters")
        private String paymentMethod;

        private BigDecimal taxAmount;
        private BigDecimal shippingAmount;
        private BigDecimal discountAmount;

        @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
        private String notes;

        @Size(max = 100, message = "Created by cannot exceed 100 characters")
        private String createdBy;

        @NotEmpty(message = "Order items are required")
        private List<PurchaseOrderItemDto.CreatePurchaseOrderItemDto> orderItems;
    }

    /**
     * DTO for updating existing purchase orders
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdatePurchaseOrderDto {

        private LocalDateTime expectedDeliveryDate;

        @Size(max = 500, message = "Shipping address cannot exceed 500 characters")
        private String shippingAddress;

        private Supplier.PaymentTerms paymentTerms;

        @Size(max = 100, message = "Payment method cannot exceed 100 characters")
        private String paymentMethod;

        private BigDecimal taxAmount;
        private BigDecimal shippingAmount;
        private BigDecimal discountAmount;

        @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
        private String notes;

        private List<PurchaseOrderItemDto.UpdatePurchaseOrderItemDto> orderItems;
    }

    /**
     * DTO for purchase order approval
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApprovePurchaseOrderDto {

        @NotBlank(message = "Approved by is required")
        @Size(max = 100, message = "Approved by cannot exceed 100 characters")
        private String approvedBy;

        @Size(max = 500, message = "Approval notes cannot exceed 500 characters")
        private String approvalNotes;
    }

    /**
     * DTO for receiving purchase order items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReceivePurchaseOrderDto {

        @NotBlank(message = "Received by is required")
        @Size(max = 100, message = "Received by cannot exceed 100 characters")
        private String receivedBy;

        @NotNull(message = "Actual delivery date is required")
        private LocalDateTime actualDeliveryDate;

        @Size(max = 500, message = "Receiving notes cannot exceed 500 characters")
        private String receivingNotes;

        @NotEmpty(message = "Received items are required")
        private List<PurchaseOrderItemDto.ReceivePurchaseOrderItemDto> receivedItems;
    }

    /**
     * Summary DTO for purchase order lists
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseOrderSummaryDto {
        private Long id;
        private String orderNumber;
        private Long supplierId;
        private String supplierName;
        private PurchaseOrder.OrderStatus status;
        private LocalDateTime orderDate;
        private LocalDateTime expectedDeliveryDate;
        private BigDecimal totalAmount;
        private Boolean isOverdue;
        private Double receivedPercentage;
        private Integer totalQuantity;
    }
}