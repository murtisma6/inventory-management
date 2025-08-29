package com.inventory.management.inventorytracking.dto;

import com.inventory.management.inventorytracking.model.Location;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Location Data Transfer Object
 *
 * Used for API requests and responses related to location operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {

    private Long id;

    @NotBlank(message = "Location name is required")
    @Size(min = 2, max = 100, message = "Location name must be between 2 and 100 characters")
    private String name;

    private Location.LocationType type;
    private String typeDescription;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @Size(max = 100, message = "Contact person name cannot exceed 100 characters")
    private String contactPerson;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phone;

    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private Boolean canHoldInventory;
    private Double totalInventoryValue;
    private Integer totalQuantity;
    private Boolean hasStock;

    private List<StockLevelDto> stockLevels;

    /**
     * DTO for creating new locations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateLocationDto {

        @NotBlank(message = "Location name is required")
        @Size(min = 2, max = 100, message = "Location name must be between 2 and 100 characters")
        private String name;

        private Location.LocationType type;

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 100, message = "Contact person name cannot exceed 100 characters")
        private String contactPerson;

        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phone;

        @Size(max = 100, message = "Email cannot exceed 100 characters")
        private String email;

        @Builder.Default
        private Boolean isActive = true;
    }

    /**
     * DTO for updating existing locations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateLocationDto {

        @Size(min = 2, max = 100, message = "Location name must be between 2 and 100 characters")
        private String name;

        private Location.LocationType type;

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 100, message = "Contact person name cannot exceed 100 characters")
        private String contactPerson;

        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phone;

        @Size(max = 100, message = "Email cannot exceed 100 characters")
        private String email;

        private Boolean isActive;
    }

    /**
     * Summary DTO for lightweight location representation
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationSummaryDto {
        private Long id;
        private String name;
        private Location.LocationType type;
        private Boolean isActive;
        private Integer totalQuantity;
        private Double totalInventoryValue;
    }
}