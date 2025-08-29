package com.inventory.management.productcatalog.controller;

import com.inventory.management.productcatalog.dto.ProductDto;
import com.inventory.management.productcatalog.service.ProductService;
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

import java.math.BigDecimal;
import java.util.List;

/**
 * Product Controller
 *
 * REST API endpoints for product management operations.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing products in the catalog")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new product in the catalog")
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto.CreateProductDto createProductDto) {
        log.info("Creating new product: {}", createProductDto.getName());
        ProductDto createdProduct = productService.createProduct(createProductDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates an existing product by ID")
    public ResponseEntity<ProductDto> updateProduct(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Valid @RequestBody ProductDto.UpdateProductDto updateProductDto) {
        log.info("Updating product with ID: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, updateProductDto);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Deletes a product by ID")
    public ResponseEntity<Void> deleteProduct(@Parameter(description = "Product ID") @PathVariable Long id) {
        log.info("Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a product by its ID")
    public ResponseEntity<ProductDto> getProductById(@Parameter(description = "Product ID") @PathVariable Long id) {
        log.debug("Fetching product with ID: {}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU", description = "Retrieves a product by its SKU")
    public ResponseEntity<ProductDto> getProductBySku(@Parameter(description = "Product SKU") @PathVariable String sku) {
        log.debug("Fetching product with SKU: {}", sku);
        ProductDto product = productService.getProductBySku(sku);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all products with optional pagination and filtering")
    public ResponseEntity<?> getAllProducts(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active) {

        if (size == 0) {
            // Return all products without pagination
            List<ProductDto> products = active != null && active ?
                productService.getActiveProducts() : productService.getAllProducts();
            return ResponseEntity.ok(products);
        } else {
            // Return paginated results
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductDto> products = active != null && active ?
                productService.getActiveProducts(pageable) : productService.getProducts(pageable);
            return ResponseEntity.ok(products);
        }
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieves products by category ID")
    public ResponseEntity<?> getProductsByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        if (size == 0) {
            List<ProductDto> products = productService.getProductsByCategory(categoryId);
            return ResponseEntity.ok(products);
        } else {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductDto> products = productService.getProductsByCategory(categoryId, pageable);
            return ResponseEntity.ok(products);
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Advanced search for products with multiple criteria")
    public ResponseEntity<Page<ProductDto>> searchProducts(
            @Parameter(description = "Product name") @RequestParam(required = false) String name,
            @Parameter(description = "Product SKU") @RequestParam(required = false) String sku,
            @Parameter(description = "Category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Minimum price") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Active status") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        log.debug("Searching products with criteria - name: {}, sku: {}, categoryId: {}", name, sku, categoryId);
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductDto> products = productService.searchProducts(name, sku, categoryId, minPrice, maxPrice, active, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search/name")
    @Operation(summary = "Search by name", description = "Simple search by product name")
    public ResponseEntity<List<ProductDto>> searchByName(@Parameter(description = "Search term") @RequestParam String name) {
        log.debug("Searching products by name: {}", name);
        List<ProductDto> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get products by price range", description = "Retrieves products within a price range")
    public ResponseEntity<?> getProductsByPriceRange(
            @Parameter(description = "Minimum price") @RequestParam BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam BigDecimal maxPrice,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        if (size == 0) {
            List<ProductDto> products = productService.getProductsByPriceRange(minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } else {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductDto> products = productService.getProductsByPriceRange(minPrice, maxPrice, pageable);
            return ResponseEntity.ok(products);
        }
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Toggle product status", description = "Activates or deactivates a product")
    public ResponseEntity<ProductDto> toggleProductStatus(@Parameter(description = "Product ID") @PathVariable Long id) {
        log.info("Toggling status for product ID: {}", id);
        ProductDto product = productService.toggleProductStatus(id);
        return ResponseEntity.ok(product);
    }

    @PutMapping("/{id}/pricing")
    @Operation(summary = "Update product pricing", description = "Updates product unit cost and selling price")
    public ResponseEntity<ProductDto> updateProductPricing(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Parameter(description = "Unit cost") @RequestParam BigDecimal unitCost,
            @Parameter(description = "Selling price") @RequestParam BigDecimal sellingPrice) {
        log.info("Updating pricing for product ID: {}", id);
        ProductDto product = productService.updateProductPricing(id, unitCost, sellingPrice);
        return ResponseEntity.ok(product);
    }

    @PutMapping("/{id}/stock-levels")
    @Operation(summary = "Update stock levels", description = "Updates product minimum and maximum stock levels")
    public ResponseEntity<ProductDto> updateProductStockLevels(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Parameter(description = "Minimum stock level") @RequestParam Integer minStockLevel,
            @Parameter(description = "Maximum stock level") @RequestParam(required = false) Integer maxStockLevel) {
        log.info("Updating stock levels for product ID: {}", id);
        ProductDto product = productService.updateProductStockLevels(id, minStockLevel, maxStockLevel);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/stock-management")
    @Operation(summary = "Get products with stock management", description = "Retrieves products that have stock level management configured")
    public ResponseEntity<List<ProductDto>> getProductsWithStockManagement() {
        log.debug("Fetching products with stock management");
        List<ProductDto> products = productService.getProductsWithStockManagement();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recently added products", description = "Retrieves recently added products")
    public ResponseEntity<List<ProductDto>> getRecentlyAddedProducts(@Parameter(description = "Number of products") @RequestParam(defaultValue = "10") int limit) {
        log.debug("Fetching recently added products, limit: {}", limit);
        List<ProductDto> products = productService.getRecentlyAddedProducts(limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/unit-of-measure/{uom}")
    @Operation(summary = "Get products by unit of measure", description = "Retrieves products by unit of measure")
    public ResponseEntity<List<ProductDto>> getProductsByUnitOfMeasure(@Parameter(description = "Unit of measure") @PathVariable String uom) {
        log.debug("Fetching products by unit of measure: {}", uom);
        List<ProductDto> products = productService.getProductsByUnitOfMeasure(uom);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get product statistics", description = "Retrieves product catalog statistics")
    public ResponseEntity<ProductService.ProductStatistics> getProductStatistics() {
        log.debug("Fetching product statistics");
        ProductService.ProductStatistics statistics = productService.getProductStatistics();
        return ResponseEntity.ok(statistics);
    }
}