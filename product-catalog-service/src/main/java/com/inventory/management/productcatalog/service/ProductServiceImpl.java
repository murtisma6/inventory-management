package com.inventory.management.productcatalog.service;

import com.inventory.management.productcatalog.dto.ProductDto;
import com.inventory.management.productcatalog.exception.ResourceNotFoundException;
import com.inventory.management.productcatalog.exception.ResourceConflictException;
import com.inventory.management.productcatalog.model.Category;
import com.inventory.management.productcatalog.model.Product;
import com.inventory.management.productcatalog.repository.CategoryRepository;
import com.inventory.management.productcatalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Product Service Implementation
 *
 * Implements business logic for product management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public ProductDto createProduct(ProductDto.CreateProductDto createProductDto) {
        log.debug("Creating new product: {}", createProductDto.getName());

        // Validate product data
        validateProductData(createProductDto);

        // Check if SKU already exists
        if (productRepository.existsBySku(createProductDto.getSku())) {
            throw new ResourceConflictException("Product SKU already exists: " + createProductDto.getSku());
        }

        // Get category
        Category category = categoryRepository.findById(createProductDto.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + createProductDto.getCategoryId()));

        Product product = Product.builder()
            .sku(createProductDto.getSku())
            .name(createProductDto.getName())
            .description(createProductDto.getDescription())
            .category(category)
            .unitOfMeasure(createProductDto.getUnitOfMeasure())
            .unitCost(createProductDto.getUnitCost())
            .sellingPrice(createProductDto.getSellingPrice())
            .minStockLevel(createProductDto.getMinStockLevel())
            .maxStockLevel(createProductDto.getMaxStockLevel())
            .isActive(createProductDto.getIsActive())
            .build();

        Product savedProduct = productRepository.save(product);
        log.info("Created product with ID: {}", savedProduct.getId());

        return mapToDto(savedProduct);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto.UpdateProductDto updateProductDto) {
        log.debug("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        // Update fields if provided
        if (updateProductDto.getName() != null) {
            product.setName(updateProductDto.getName());
        }

        if (updateProductDto.getDescription() != null) {
            product.setDescription(updateProductDto.getDescription());
        }

        if (updateProductDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(updateProductDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + updateProductDto.getCategoryId()));
            product.setCategory(category);
        }

        if (updateProductDto.getUnitOfMeasure() != null) {
            product.setUnitOfMeasure(updateProductDto.getUnitOfMeasure());
        }

        if (updateProductDto.getUnitCost() != null) {
            product.setUnitCost(updateProductDto.getUnitCost());
        }

        if (updateProductDto.getSellingPrice() != null) {
            product.setSellingPrice(updateProductDto.getSellingPrice());
        }

        if (updateProductDto.getMinStockLevel() != null) {
            product.setMinStockLevel(updateProductDto.getMinStockLevel());
        }

        if (updateProductDto.getMaxStockLevel() != null) {
            product.setMaxStockLevel(updateProductDto.getMaxStockLevel());
        }

        if (updateProductDto.getIsActive() != null) {
            product.setIsActive(updateProductDto.getIsActive());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Updated product with ID: {}", updatedProduct.getId());

        return mapToDto(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.debug("Deleting product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        productRepository.delete(product);
        log.info("Deleted product with ID: {}", id);
    }

    @Override
    public ProductDto getProductById(Long id) {
        log.debug("Fetching product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        return mapToDto(product);
    }

    @Override
    public ProductDto getProductBySku(String sku) {
        log.debug("Fetching product with SKU: {}", sku);

        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));

        return mapToDto(product);
    }

    @Override
    public List<ProductDto> getAllProducts() {
        log.debug("Fetching all products");

        List<Product> products = productRepository.findAll();
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public Page<ProductDto> getProducts(Pageable pageable) {
        log.debug("Fetching products with pagination - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Product> products = productRepository.findAll(pageable);
        return products.map(this::mapToDto);
    }

    @Override
    public List<ProductDto> getActiveProducts() {
        log.debug("Fetching active products");

        List<Product> products = productRepository.findByIsActiveTrue();
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public Page<ProductDto> getActiveProducts(Pageable pageable) {
        log.debug("Fetching active products with pagination");

        Page<Product> products = productRepository.findByIsActiveTrue(pageable);
        return products.map(this::mapToDto);
    }

    @Override
    public List<ProductDto> getProductsByCategory(Long categoryId) {
        log.debug("Fetching products by category ID: {}", categoryId);

        List<Product> products = productRepository.findByCategoryId(categoryId);
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public Page<ProductDto> getProductsByCategory(Long categoryId, Pageable pageable) {
        log.debug("Fetching products by category ID: {} with pagination", categoryId);

        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        return products.map(this::mapToDto);
    }

    @Override
    public Page<ProductDto> searchProducts(String name, String sku, Long categoryId,
                                         BigDecimal minPrice, BigDecimal maxPrice,
                                         Boolean isActive, Pageable pageable) {
        log.debug("Searching products with criteria - name: {}, sku: {}, categoryId: {}", name, sku, categoryId);

        Page<Product> products = productRepository.searchProducts(name, sku, categoryId, minPrice, maxPrice, isActive, pageable);
        return products.map(this::mapToDto);
    }

    @Override
    public List<ProductDto> searchProductsByName(String name) {
        log.debug("Searching products by name: {}", name);

        List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Fetching products by price range: {} - {}", minPrice, maxPrice);

        List<Product> products = productRepository.findBySellingPriceBetween(minPrice, maxPrice);
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public Page<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.debug("Fetching products by price range with pagination");

        Page<Product> products = productRepository.findBySellingPriceBetween(minPrice, maxPrice, pageable);
        return products.map(this::mapToDto);
    }

    @Override
    @Transactional
    public ProductDto toggleProductStatus(Long id) {
        log.debug("Toggling status for product ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setIsActive(!product.getIsActive());
        Product updatedProduct = productRepository.save(product);

        log.info("Toggled status for product ID: {} to {}", id, updatedProduct.getIsActive());
        return mapToDto(updatedProduct);
    }

    @Override
    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }

    @Override
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    @Override
    @Transactional
    public ProductDto updateProductPricing(Long id, BigDecimal unitCost, BigDecimal sellingPrice) {
        log.debug("Updating pricing for product ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setUnitCost(unitCost);
        product.setSellingPrice(sellingPrice);

        Product updatedProduct = productRepository.save(product);
        log.info("Updated pricing for product ID: {}", id);

        return mapToDto(updatedProduct);
    }

    @Override
    @Transactional
    public ProductDto updateProductStockLevels(Long id, Integer minStockLevel, Integer maxStockLevel) {
        log.debug("Updating stock levels for product ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setMinStockLevel(minStockLevel);
        product.setMaxStockLevel(maxStockLevel);

        Product updatedProduct = productRepository.save(product);
        log.info("Updated stock levels for product ID: {}", id);

        return mapToDto(updatedProduct);
    }

    @Override
    public List<ProductDto> getProductsWithStockManagement() {
        log.debug("Fetching products with stock management");

        List<Product> products = productRepository.findProductsWithStockManagement();
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public ProductStatistics getProductStatistics() {
        log.debug("Fetching product statistics");

        Long totalProducts = productRepository.count();
        Long activeProducts = productRepository.countByIsActiveTrue();
        Long inactiveProducts = totalProducts - activeProducts;

        // Get price statistics
        Object[] priceStats = productRepository.getPriceStatistics();
        BigDecimal minPrice = priceStats[0] != null ? (BigDecimal) priceStats[0] : BigDecimal.ZERO;
        BigDecimal maxPrice = priceStats[1] != null ? (BigDecimal) priceStats[1] : BigDecimal.ZERO;
        BigDecimal avgPrice = priceStats[2] != null ? (BigDecimal) priceStats[2] : BigDecimal.ZERO;

        return new ProductStatistics() {
            @Override
            public Long getTotalProducts() { return totalProducts; }

            @Override
            public Long getActiveProducts() { return activeProducts; }

            @Override
            public Long getInactiveProducts() { return inactiveProducts; }

            @Override
            public BigDecimal getAverageSellingPrice() { return avgPrice; }

            @Override
            public BigDecimal getMinSellingPrice() { return minPrice; }

            @Override
            public BigDecimal getMaxSellingPrice() { return maxPrice; }
        };
    }

    @Override
    @Transactional
    public void bulkUpdateProductStatus(List<Long> productIds, Boolean isActive) {
        log.debug("Bulk updating status for {} products", productIds.size());

        List<Product> products = productRepository.findAllById(productIds);
        products.forEach(product -> product.setIsActive(isActive));

        productRepository.saveAll(products);
        log.info("Bulk updated status for {} products to {}", products.size(), isActive);
    }

    @Override
    public List<ProductDto> getRecentlyAddedProducts(int limit) {
        log.debug("Fetching recently added products, limit: {}", limit);

        List<Product> products = productRepository.findAllByOrderByCreatedAtDesc();
        return products.stream()
            .limit(limit)
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getProductsByUnitOfMeasure(String unitOfMeasure) {
        log.debug("Fetching products by unit of measure: {}", unitOfMeasure);

        List<Product> products = productRepository.findByUnitOfMeasure(unitOfMeasure);
        return products.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Override
    public void validateProductData(ProductDto.CreateProductDto productDto) {
        // Validate that selling price is greater than unit cost
        if (productDto.getUnitCost() != null && productDto.getSellingPrice() != null &&
            productDto.getSellingPrice().compareTo(productDto.getUnitCost()) <= 0) {
            throw new IllegalArgumentException("Selling price must be greater than unit cost");
        }

        // Validate stock levels
        if (productDto.getMinStockLevel() != null && productDto.getMaxStockLevel() != null &&
            productDto.getMaxStockLevel() <= productDto.getMinStockLevel()) {
            throw new IllegalArgumentException("Maximum stock level must be greater than minimum stock level");
        }
    }

    /**
     * Maps Product entity to ProductDto
     */
    private ProductDto mapToDto(Product product) {
        return ProductDto.builder()
            .id(product.getId())
            .sku(product.getSku())
            .name(product.getName())
            .description(product.getDescription())
            .categoryId(product.getCategory().getId())
            .categoryName(product.getCategory().getName())
            .categoryFullPath(product.getCategory().getFullPath())
            .unitOfMeasure(product.getUnitOfMeasure())
            .unitCost(product.getUnitCost())
            .sellingPrice(product.getSellingPrice())
            .minStockLevel(product.getMinStockLevel())
            .maxStockLevel(product.getMaxStockLevel())
            .isActive(product.getIsActive())
            .createdAt(product.getCreatedAt())
            .updatedAt(product.getUpdatedAt())
            .profitMargin(product.getProfitMargin())
            .fullPath(product.getFullPath())
            .build();
    }
}