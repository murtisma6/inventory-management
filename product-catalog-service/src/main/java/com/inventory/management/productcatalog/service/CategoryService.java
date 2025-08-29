package com.inventory.management.productcatalog.service;

import com.inventory.management.productcatalog.dto.CategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Category Service Interface
 *
 * Defines business operations for category management.
 */
public interface CategoryService {

    /**
     * Create a new category
     */
    CategoryDto createCategory(CategoryDto categoryDto);

    /**
     * Update an existing category
     */
    CategoryDto updateCategory(Long id, CategoryDto categoryDto);

    /**
     * Delete a category by ID
     */
    void deleteCategory(Long id);

    /**
     * Get category by ID
     */
    CategoryDto getCategoryById(Long id);

    /**
     * Get all categories
     */
    List<CategoryDto> getAllCategories();

    /**
     * Get categories with pagination
     */
    Page<CategoryDto> getCategories(Pageable pageable);

    /**
     * Get root categories (no parent)
     */
    List<CategoryDto> getRootCategories();

    /**
     * Get subcategories of a parent category
     */
    List<CategoryDto> getSubCategories(Long parentId);

    /**
     * Get category hierarchy as tree
     */
    List<CategoryDto> getCategoryHierarchy();

    /**
     * Search categories by name
     */
    List<CategoryDto> searchCategories(String name);

    /**
     * Activate/deactivate category
     */
    CategoryDto toggleCategoryStatus(Long id);

    /**
     * Check if category exists
     */
    boolean existsById(Long id);

    /**
     * Check if category name exists
     */
    boolean existsByName(String name);

    /**
     * Get category with product count
     */
    CategoryDto getCategoryWithProductCount(Long id);

    /**
     * Move category to new parent
     */
    CategoryDto moveCategory(Long categoryId, Long newParentId);
}