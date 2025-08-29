package com.inventory.management.productcatalog.controller;

import com.inventory.management.productcatalog.dto.CategoryDto;
import com.inventory.management.productcatalog.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Category Controller
 *
 * REST API endpoints for category management operations.
 */
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Category Management", description = "APIs for managing product categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create a new category", description = "Creates a new product category")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        log.info("Creating new category: {}", categoryDto.getName());
        CategoryDto createdCategory = categoryService.createCategory(categoryDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Updates an existing category by ID")
    public ResponseEntity<CategoryDto> updateCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @Valid @RequestBody CategoryDto categoryDto) {
        log.info("Updating category with ID: {}", id);
        CategoryDto updatedCategory = categoryService.updateCategory(id, categoryDto);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Deletes a category by ID")
    public ResponseEntity<Void> deleteCategory(@Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("Deleting category with ID: {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieves a category by its ID")
    public ResponseEntity<CategoryDto> getCategoryById(@Parameter(description = "Category ID") @PathVariable Long id) {
        log.debug("Fetching category with ID: {}", id);
        CategoryDto category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieves all categories with optional pagination")
    public ResponseEntity<?> getAllCategories(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        if (size == 0) {
            // Return all categories without pagination
            List<CategoryDto> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(categories);
        } else {
            // Return paginated results
            Pageable pageable = PageRequest.of(page, size);
            Page<CategoryDto> categories = categoryService.getCategories(pageable);
            return ResponseEntity.ok(categories);
        }
    }

    @GetMapping("/root")
    @Operation(summary = "Get root categories", description = "Retrieves all root categories (no parent)")
    public ResponseEntity<List<CategoryDto>> getRootCategories() {
        log.debug("Fetching root categories");
        List<CategoryDto> categories = categoryService.getRootCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}/subcategories")
    @Operation(summary = "Get subcategories", description = "Retrieves subcategories of a parent category")
    public ResponseEntity<List<CategoryDto>> getSubCategories(@Parameter(description = "Parent category ID") @PathVariable Long id) {
        log.debug("Fetching subcategories for category ID: {}", id);
        List<CategoryDto> categories = categoryService.getSubCategories(id);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/hierarchy")
    @Operation(summary = "Get category hierarchy", description = "Retrieves complete category hierarchy as tree")
    public ResponseEntity<List<CategoryDto>> getCategoryHierarchy() {
        log.debug("Fetching category hierarchy");
        List<CategoryDto> categories = categoryService.getCategoryHierarchy();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/search")
    @Operation(summary = "Search categories", description = "Searches categories by name")
    public ResponseEntity<List<CategoryDto>> searchCategories(@Parameter(description = "Search term") @RequestParam String name) {
        log.debug("Searching categories with name: {}", name);
        List<CategoryDto> categories = categoryService.searchCategories(name);
        return ResponseEntity.ok(categories);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Toggle category status", description = "Activates or deactivates a category")
    public ResponseEntity<CategoryDto> toggleCategoryStatus(@Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("Toggling status for category ID: {}", id);
        CategoryDto category = categoryService.toggleCategoryStatus(id);
        return ResponseEntity.ok(category);
    }

    @GetMapping("/{id}/with-product-count")
    @Operation(summary = "Get category with product count", description = "Retrieves category with product count information")
    public ResponseEntity<CategoryDto> getCategoryWithProductCount(@Parameter(description = "Category ID") @PathVariable Long id) {
        log.debug("Fetching category with product count for ID: {}", id);
        CategoryDto category = categoryService.getCategoryWithProductCount(id);
        return ResponseEntity.ok(category);
    }

    @PutMapping("/{id}/move")
    @Operation(summary = "Move category", description = "Moves a category to a new parent category")
    public ResponseEntity<CategoryDto> moveCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @Parameter(description = "New parent category ID") @RequestParam(required = false) Long newParentId) {
        log.info("Moving category {} to new parent {}", id, newParentId);
        CategoryDto category = categoryService.moveCategory(id, newParentId);
        return ResponseEntity.ok(category);
    }
}