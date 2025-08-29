package com.inventory.management.productcatalog.repository;

import com.inventory.management.productcatalog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Category Repository
 *
 * Provides data access operations for Category entities.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Find category by name (case-insensitive)
     */
    Optional<Category> findByNameIgnoreCase(String name);

    /**
     * Find all root categories (categories with no parent)
     */
    List<Category> findByParentCategoryIsNull();

    /**
     * Find all subcategories of a given parent category
     */
    List<Category> findByParentCategoryId(Long parentCategoryId);

    /**
     * Find all active categories
     */
    List<Category> findByIsActiveTrue();

    /**
     * Find all inactive categories
     */
    List<Category> findByIsActiveFalse();

    /**
     * Check if category name exists (excluding current category for updates)
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /**
     * Check if category name exists
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find categories by name containing (case-insensitive)
     */
    List<Category> findByNameContainingIgnoreCase(String namePart);

    /**
     * Get category hierarchy path
     */
    @Query("SELECT c FROM Category c WHERE c.id = :categoryId")
    Optional<Category> findCategoryWithHierarchy(@Param("categoryId") Long categoryId);

    /**
     * Find all categories ordered by hierarchy level and name
     */
    @Query("SELECT c FROM Category c LEFT JOIN c.parentCategory pc ORDER BY " +
           "CASE WHEN pc IS NULL THEN 0 ELSE 1 END, pc.name, c.name")
    List<Category> findAllOrderedByHierarchy();

    /**
     * Count products in a category (including subcategories)
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId OR p.category.parentCategory.id = :categoryId")
    Long countProductsInCategoryAndSubcategories(@Param("categoryId") Long categoryId);

    /**
     * Find categories with product count
     */
    @Query("SELECT c, COUNT(p) as productCount FROM Category c LEFT JOIN c.products p " +
           "WHERE c.isActive = true GROUP BY c ORDER BY c.name")
    List<Object[]> findCategoriesWithProductCount();
}