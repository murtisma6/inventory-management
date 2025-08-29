package com.inventory.management.productcatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Category Data Transfer Object
 *
 * Used for API requests and responses related to category operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {

    private Long id;

    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private Long parentCategoryId;
    private String parentCategoryName;

    private List<CategoryDto> subCategories;
    private List<ProductSummaryDto> products;

    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed fields
    private String fullPath;
    private Integer level;
    private Boolean isRootCategory;
    private Boolean hasSubCategories;
    private Integer totalProductCount;

    /**
     * Summary DTO for lightweight category representation
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategorySummaryDto {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive;
    }
}