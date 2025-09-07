package com.example.demo_api.controller;

import com.example.demo_api.dto.ProductDTO;
import com.example.demo_api.entity.Product;
import com.example.demo_api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(
            ApiResponse.success("Product created successfully", createdProduct), 
            HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        Page<ProductDTO> products = productService.getAllProducts(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(
            ApiResponse.success("Product retrieved successfully", product)
        );
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductBySku(@PathVariable String sku) {
        ProductDTO product = productService.getProductBySku(sku);
        return ResponseEntity.ok(
            ApiResponse.success("Product retrieved successfully", product)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @PathVariable Long id, 
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(
            ApiResponse.success("Product updated successfully", updatedProduct)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(
            ApiResponse.success("Product deleted successfully", null)
        );
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByCategory(@PathVariable String category) {
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/category/{category}/paginated")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ProductDTO> products = productService.getProductsByCategory(category, page, size);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByBrand(@PathVariable String brand) {
        List<ProductDTO> products = productService.getProductsByBrand(brand);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByStatus(@PathVariable Product.ProductStatus status) {
        List<ProductDTO> products = productService.getProductsByStatus(status);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ProductDTO> products = productService.searchProducts(q, page, size);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/price-range")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ProductDTO> products = productService.getProductsByPriceRange(minPrice, maxPrice, page, size);
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {
        List<ProductDTO> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(
            ApiResponse.success("Low stock products retrieved successfully", products)
        );
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getOutOfStockProducts() {
        List<ProductDTO> products = productService.getOutOfStockProducts();
        return ResponseEntity.ok(
            ApiResponse.success("Out of stock products retrieved successfully", products)
        );
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProductStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        ProductDTO updatedProduct = productService.updateProductStock(id, quantity);
        return ResponseEntity.ok(
            ApiResponse.success("Product stock updated successfully", updatedProduct)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProductStatus(
            @PathVariable Long id,
            @RequestParam Product.ProductStatus status) {
        ProductDTO updatedProduct = productService.updateProductStatus(id, status);
        return ResponseEntity.ok(
            ApiResponse.success("Product status updated successfully", updatedProduct)
        );
    }

    @PatchMapping("/{id}/add-stock")
    public ResponseEntity<ApiResponse<ProductDTO>> addStock(
            @PathVariable Long id,
            @RequestParam Integer amount) {
        ProductDTO updatedProduct = productService.addStock(id, amount);
        return ResponseEntity.ok(
            ApiResponse.success("Stock added successfully", updatedProduct)
        );
    }

    @PatchMapping("/{id}/remove-stock")
    public ResponseEntity<ApiResponse<ProductDTO>> removeStock(
            @PathVariable Long id,
            @RequestParam Integer amount) {
        ProductDTO updatedProduct = productService.removeStock(id, amount);
        return ResponseEntity.ok(
            ApiResponse.success("Stock removed successfully", updatedProduct)
        );
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        List<String> categories = productService.getCategories();
        return ResponseEntity.ok(
            ApiResponse.success("Categories retrieved successfully", categories)
        );
    }

    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<String>>> getBrands() {
        List<String> brands = productService.getBrands();
        return ResponseEntity.ok(
            ApiResponse.success("Brands retrieved successfully", brands)
        );
    }

    @GetMapping("/most-expensive")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getMostExpensiveProducts(
            @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getMostExpensiveProducts(limit);
        return ResponseEntity.ok(
            ApiResponse.success("Most expensive products retrieved successfully", products)
        );
    }

    @GetMapping("/newest")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getNewestProducts(
            @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getNewestProducts(limit);
        return ResponseEntity.ok(
            ApiResponse.success("Newest products retrieved successfully", products)
        );
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getFeaturedProducts(
            @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getFeaturedProducts(limit);
        return ResponseEntity.ok(
            ApiResponse.success("Featured products retrieved successfully", products)
        );
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductStatistics() {
        Map<String, Object> statistics = productService.getProductStatistics();
        return ResponseEntity.ok(
            ApiResponse.success("Statistics retrieved successfully", statistics)
        );
    }

    @GetMapping("/advanced-search")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> advancedSearch(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Product.ProductStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ProductDTO> products = productService.searchProductsByCriteria(
            category, brand, status, minPrice, maxPrice, page, size
        );
        return ResponseEntity.ok(
            ApiResponse.success("Products retrieved successfully", products)
        );
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> createMultipleProducts(
            @Valid @RequestBody List<ProductDTO> productDTOs) {
        List<ProductDTO> createdProducts = productService.createMultipleProducts(productDTOs);
        return new ResponseEntity<>(
            ApiResponse.success("Products created successfully", createdProducts),
            HttpStatus.CREATED
        );
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(
            ApiResponse.success("Product Management API is running", "OK")
        );
    }
}

class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Object errors;
    private long timestamp;
    
    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }
    
    public static <T> ApiResponse<T> error(String message, Object errors) {
        ApiResponse<T> response = new ApiResponse<>(false, message, null);
        response.setErrors(errors);
        return response;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public Object getErrors() {
        return errors;
    }
    
    public void setErrors(Object errors) {
        this.errors = errors;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}