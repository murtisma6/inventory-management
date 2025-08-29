package com.inventory.management.suppliermanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Supplier Entity
 *
 * Represents a supplier in the procurement system with contact information,
 * performance metrics, and relationship management.
 */
@Entity
@Table(name = "suppliers", indexes = {
    @Index(name = "idx_supplier_name", columnList = "name"),
    @Index(name = "idx_supplier_email", columnList = "email"),
    @Index(name = "idx_supplier_active", columnList = "is_active"),
    @Index(name = "idx_supplier_rating", columnList = "rating")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Supplier name is required")
    @Size(min = 2, max = 255, message = "Supplier name must be between 2 and 255 characters")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @NotBlank(message = "Contact person is required")
    @Size(min = 2, max = 100, message = "Contact person name must be between 2 and 100 characters")
    @Column(name = "contact_person", nullable = false, length = 100)
    private String contactPerson;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    @Column(name = "phone", length = 20)
    private String phone;

    @Size(max = 20, message = "Mobile number cannot exceed 20 characters")
    @Column(name = "mobile", length = 20)
    private String mobile;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    @Column(name = "address", length = 500)
    private String address;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    @Size(max = 100, message = "State cannot exceed 100 characters")
    @Column(name = "state", length = 100)
    private String state;

    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    @Size(max = 100, message = "Website cannot exceed 100 characters")
    @Column(name = "website", length = 100)
    private String website;

    @Size(max = 50, message = "Tax ID cannot exceed 50 characters")
    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_terms")
    private PaymentTerms paymentTerms;

    @Min(value = 0, message = "Lead time cannot be negative")
    @Column(name = "lead_time_days")
    @Builder.Default
    private Integer leadTimeDays = 0;

    @DecimalMin(value = "0.0", inclusive = false, message = "Minimum order value must be positive")
    @Column(name = "minimum_order_value", precision = 12, scale = 2)
    private java.math.BigDecimal minimumOrderValue;

    @DecimalMin(value = "0.0", inclusive = true, message = "Rating cannot be negative")
    @DecimalMax(value = "5.0", inclusive = true, message = "Rating cannot exceed 5.0")
    @Column(name = "rating", precision = 3, scale = 2)
    @Builder.Default
    private java.math.BigDecimal rating = java.math.BigDecimal.valueOf(3.0);

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<SupplierProduct> supplierProducts = new ArrayList<>();

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PurchaseOrder> purchaseOrders = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Payment terms enumeration
     */
    public enum PaymentTerms {
        NET_15("Net 15 days"),
        NET_30("Net 30 days"),
        NET_45("Net 45 days"),
        NET_60("Net 60 days"),
        COD("Cash on Delivery"),
        PREPAID("Prepaid");

        private final String description;

        PaymentTerms(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Get the full address as a formatted string
     */
    public String getFullAddress() {
        StringBuilder address = new StringBuilder();
        if (this.address != null) address.append(this.address);
        if (city != null) {
            if (address.length() > 0) address.append(", ");
            address.append(city);
        }
        if (state != null) {
            if (address.length() > 0) address.append(", ");
            address.append(state);
        }
        if (postalCode != null) {
            if (address.length() > 0) address.append(" ");
            address.append(postalCode);
        }
        if (country != null) {
            if (address.length() > 0) address.append(", ");
            address.append(country);
        }
        return address.toString();
    }

    /**
     * Check if supplier meets minimum order value requirement
     */
    public boolean meetsMinimumOrderValue(java.math.BigDecimal orderValue) {
        return minimumOrderValue == null || orderValue.compareTo(minimumOrderValue) >= 0;
    }

    /**
     * Get supplier performance status based on rating
     */
    public String getPerformanceStatus() {
        if (rating == null) return "Unknown";
        if (rating.compareTo(java.math.BigDecimal.valueOf(4.5)) >= 0) return "Excellent";
        if (rating.compareTo(java.math.BigDecimal.valueOf(4.0)) >= 0) return "Good";
        if (rating.compareTo(java.math.BigDecimal.valueOf(3.0)) >= 0) return "Average";
        if (rating.compareTo(java.math.BigDecimal.valueOf(2.0)) >= 0) return "Below Average";
        return "Poor";
    }

    /**
     * Get total number of products supplied
     */
    public int getTotalProductsSupplied() {
        return supplierProducts != null ? supplierProducts.size() : 0;
    }

    /**
     * Get total number of active purchase orders
     */
    public long getActivePurchaseOrdersCount() {
        return purchaseOrders != null ?
            purchaseOrders.stream().filter(PurchaseOrder::getIsActive).count() : 0;
    }
}