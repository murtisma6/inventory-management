package com.inventory.management.productcatalog.service;

import com.inventory.management.productcatalog.dto.CategoryDto;
import com.inventory.management.productcatalog.exception.ResourceNotFoundException;
import com.inventory.management.productcatalog.exception.ResourceConflictException;
import com.inventory.management.productcatalog.model.Category;
import com.inventory.management.productcatalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Category Service Implementation
 *
 * Implements business logic for category management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        log.debug("Creating new category: {}", categoryDto.getName());

        // Check if category name already exists
        if (categoryRepository.existsByNameIgnoreCase(categoryDto.getName())) {
            throw new ResourceConflictException("Category name already exists: " + categoryDto.getName());
        }

        // Validate parent category if provided
        Category parentCategory = null;
        if (categoryDto.getParentCategoryId() != null) {
            parentCategory = categoryRepository.findById(categoryDto.getParentCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with ID: " + categoryDto.getParentCategoryId()));
        }

        Category category = Category.builder()
            .name(categoryDto.getName())
            .description(categoryDto.getDescription())
            .parentCategory(parentCategory)
            .isActive(categoryDto.getIsActive() != null ? categoryDto.getIsActive() : true)
            .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Created category with ID: {}", savedCategory.getId());

        return mapToDto(savedCategory);
    }

    @Override
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        log.debug("Updating category with ID: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        // Check if name conflicts with existing category (excluding current)
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryDto.getName(), id)) {
            throw new ResourceConflictException("Category name already exists: " + categoryDto.getName());
        }

        // Validate parent category if provided
        Category parentCategory = null;
        if (categoryDto.getParentCategoryId() != null) {
            // Prevent circular reference
            if (categoryDto.getParentCategoryId().equals(id)) {
                throw new ResourceConflictException("Category cannot be its own parent");
            }

            parentCategory = categoryRepository.findById(categoryDto.getParentCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with ID: " + categoryDto.getParentCategoryId()));
        }

        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setParentCategory(parentCategory);
        if (categoryDto.getIsActive() != null) {
            category.setIsActive(categoryDto.getIsActive());
        }

        Category updatedCategory = categoryRepository.save(category);
        log.info("Updated category with ID: {}", updatedCategory.getId());

        return mapToDto(updatedCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        log.debug("Deleting category with ID: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        // Check if category has subcategories
        if (!category.getSubCategories().isEmpty()) {
            throw new ResourceConflictException("Cannot delete category with subcategories. Move or delete subcategories first.");
        }

        // Check if category has products
        if (!category.getProducts().isEmpty()) {
            throw new ResourceConflictException("Cannot delete category with products. Move products to another category first.");
        }

        categoryRepository.delete(category);
        log.info("Deleted category with ID: {}", id);
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        log.debug("Fetching category with ID: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        return mapToDto(category);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        log.debug("Fetching all categories");

        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public Page<CategoryDto> getCategories(Pageable pageable) {
        log.debug("Fetching categories with pagination - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Category> categories = categoryRepository.findAll(pageable);
        return categories.map(this::mapToDto);
    }

    @Override
    public List<CategoryDto> getRootCategories() {
        log.debug("Fetching root categories");

        List<Category> categories = categoryRepository.findByParentCategoryIsNull();
        return categories.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> getSubCategories(Long parentId) {
        log.debug("Fetching subcategories for parent ID: {}", parentId);

        List<Category> categories = categoryRepository.findByParentCategoryId(parentId);
        return categories.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> getCategoryHierarchy() {
        log.debug("Fetching category hierarchy");

        List<Category> rootCategories = categoryRepository.findByParentCategoryIsNull();
        return rootCategories.stream()
            .map(this::mapToDtoWithHierarchy)
            .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> searchCategories(String name) {
        log.debug("Searching categories by name: {}", name);

        List<Category> categories = categoryRepository.findByNameContainingIgnoreCase(name);
        return categories.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryDto toggleCategoryStatus(Long id) {
        log.debug("Toggling status for category ID: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        category.setIsActive(!category.getIsActive());
        Category updatedCategory = categoryRepository.save(category);

        log.info("Toggled status for category ID: {} to {}", id, updatedCategory.getIsActive());
        return mapToDto(updatedCategory);
    }

    @Override
    public boolean existsById(Long id) {
        return categoryRepository.existsById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return categoryRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public CategoryDto getCategoryWithProductCount(Long id) {
        log.debug("Fetching category with product count for ID: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        CategoryDto dto = mapToDto(category);
        dto.setTotalProductCount(category.getTotalProductCount());

        return dto;
    }

    @Override
    @Transactional
    public CategoryDto moveCategory(Long categoryId, Long newParentId) {
        log.debug("Moving category {} to new parent {}", categoryId, newParentId);

        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        Category newParent = null;
        if (newParentId != null) {
            // Prevent circular reference
            if (newParentId.equals(categoryId)) {
                throw new ResourceConflictException("Category cannot be its own parent");
            }

            newParent = categoryRepository.findById(newParentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with ID: " + newParentId));
        }

        category.setParentCategory(newParent);
        Category updatedCategory = categoryRepository.save(category);

        log.info("Moved category {} to new parent {}", categoryId, newParentId);
        return mapToDto(updatedCategory);
    }

    /**
     * Maps Category entity to CategoryDto
     */
    private CategoryDto mapToDto(Category category) {
        return CategoryDto.builder()
            .id(category.getId())
            .name(category.getName())
            .description(category.getDescription())
            .parentCategoryId(category.getParentCategory() != null ? category.getParentCategory().getId() : null)
            .parentCategoryName(category.getParentCategory() != null ? category.getParentCategory().getName() : null)
            .isActive(category.getIsActive())
            .createdAt(category.getCreatedAt())
            .updatedAt(category.getUpdatedAt())
            .fullPath(category.getFullPath())
            .level(category.getLevel())
            .isRootCategory(category.isRootCategory())
            .hasSubCategories(category.hasSubCategories())
            .build();
    }

    /**
     * Maps Category entity to CategoryDto with full hierarchy
     */
    private CategoryDto mapToDtoWithHierarchy(Category category) {
        CategoryDto dto = mapToDto(category);

        if (category.hasSubCategories()) {
            List<CategoryDto> subCategoryDtos = category.getSubCategories().stream()
                .map(this::mapToDtoWithHierarchy)
                .collect(Collectors.toList());
            dto.setSubCategories(subCategoryDtos);
        }

        return dto;
    }
}