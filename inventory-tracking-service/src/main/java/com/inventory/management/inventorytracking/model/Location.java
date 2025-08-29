package com.inventory.management.inventorytracking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
 * Location Entity
 *
 * Represents a physical location where inventory is stored (warehouse, store, etc.).
 */
@Entity
@Table(name = "locations", indexes = {
    @Index(name = "idx_location_type", columnList = "type"),
    @Index(name = "idx_location_active", columnList = "is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Location name is required")
    @Size(min = 2, max = 100, message = "Location name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private LocationType type;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    @Column(name = "address", length = 500)
    private String address;

    @Size(max = 100, message = "Contact person name cannot exceed 100 characters")
    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    @Column(name = "phone", length = 20)
    private String phone;

    @Size(max = 100, message = "Email cannot exceed 100 characters")
    @Column(name = "email", length = 100)
    private String email;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<StockLevel> stockLevels = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Location types
     */
    public enum LocationType {
        WAREHOUSE("Warehouse"),
        STORE("Retail Store"),
        DISTRIBUTION_CENTER("Distribution Center"),
        SUPPLIER("Supplier Location"),
        TRANSIT("In Transit");

        private final String description;

        LocationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Check if location can hold inventory
     */
    public boolean canHoldInventory() {
        return type != LocationType.TRANSIT;
    }

    /**
     * Get total value of inventory at this location
     */
    public double getTotalInventoryValue() {
        if (stockLevels == null) {
            return 0.0;
        }
        return stockLevels.stream()
            .mapToDouble(stockLevel -> stockLevel.getTotalValue().doubleValue())
            .sum();
    }

    /**
     * Get total quantity of all products at this location
     */
    public int getTotalQuantity() {
        if (stockLevels == null) {
            return 0;
        }
        return stockLevels.stream()
            .mapToInt(StockLevel::getQuantityOnHand)
            .sum();
    }

    /**
     * Check if location has any stock
     */
    public boolean hasStock() {
        return stockLevels != null && stockLevels.stream()
            .anyMatch(stockLevel -> stockLevel.getQuantityOnHand() > 0);
    }
}