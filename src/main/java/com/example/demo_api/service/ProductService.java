package com.example.demo_api.service;

import com.example.demo_api.dto.ProductDTO;
import com.example.demo_api.entity.Product;
import com.example.demo_api.exception.ResourceNotFoundException;
import com.example.demo_api.exception.DuplicateResourceException;
import com.example.demo_api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    public ProductDTO createProduct(ProductDTO productDTO) {
        
        if (productDTO.getSku() == null || productDTO.getSku().trim().isEmpty()) {
            productDTO.setSku(generateSku());
        }
        
        if (productRepository.existsBySku(productDTO.getSku())) {
            throw new DuplicateResourceException("Product with SKU " + productDTO.getSku() + " already exists");
        }
        
        Product product = convertToEntity(productDTO);
        if (product.getStatus() == null) {
            product.setStatus(Product.ProductStatus.ACTIVE);
        }
        
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productRepository.findAll(pageable);
        
        return products.map(this::convertToDTO);
    }
    
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return convertToDTO(product);
    }
    
    @Transactional(readOnly = true)
    public ProductDTO getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return convertToDTO(product);
    }
    
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        if (productDTO.getSku() != null && 
            !existingProduct.getSku().equals(productDTO.getSku()) &&
            productRepository.existsBySku(productDTO.getSku())) {
            throw new DuplicateResourceException("Product with SKU " + productDTO.getSku() + " already exists");
        }
        
        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setQuantity(productDTO.getQuantity());
        existingProduct.setCategory(productDTO.getCategory());
        existingProduct.setBrand(productDTO.getBrand());
        if (productDTO.getSku() != null) {
            existingProduct.setSku(productDTO.getSku());
        }
        if (productDTO.getStatus() != null) {
            existingProduct.setStatus(productDTO.getStatus());
        }
        existingProduct.setWeight(productDTO.getWeight());
        existingProduct.setImageUrl(productDTO.getImageUrl());
        
        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDTO(updatedProduct);
    }
    
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        List<Product> products = productRepository.findByCategory(category);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findByCategory(category, pageable);
        return products.map(this::convertToDTO);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByBrand(String brand) {
        List<Product> products = productRepository.findByBrand(brand);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByStatus(Product.ProductStatus status) {
        List<Product> products = productRepository.findByStatus(status);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String query) {
        List<Product> products = productRepository.searchProducts(query);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.searchProducts(query, pageable);
        return products.map(this::convertToDTO);
    }
    
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findByPriceRange(minPrice, maxPrice, pageable);
        return products.map(this::convertToDTO);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts(Integer threshold) {
        List<Product> products = productRepository.findLowStockProducts(threshold != null ? threshold : 10);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getOutOfStockProducts() {
        List<Product> products = productRepository.findOutOfStockProducts();
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ProductDTO updateProductStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setQuantity(quantity);
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }
    
    public ProductDTO updateProductStatus(Long id, Product.ProductStatus status) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setStatus(status);
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }
    
    public ProductDTO addStock(Long id, Integer amount) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.addStock(amount);
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }
    
    public ProductDTO removeStock(Long id, Integer amount) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        if (!product.removeStock(amount)) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + product.getQuantity());
        }
        
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }
    
    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }
    
    @Transactional(readOnly = true)
    public List<String> getBrands() {
        return productRepository.findDistinctBrands();
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getMostExpensiveProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findMostExpensiveProducts(pageable);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getNewestProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findNewestProducts(pageable);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductDTO> getFeaturedProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findFeaturedProducts(pageable);
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getProductStatistics() {
        List<Object[]> categoryStats = productRepository.countProductsByCategory();
        List<Object[]> statusStats = productRepository.countProductsByStatus();
        List<Object[]> avgPriceByCategory = productRepository.getAveragePriceByCategory();
        
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.findByStatus(Product.ProductStatus.ACTIVE).size();
        BigDecimal totalInventoryValue = productRepository.getTotalInventoryValue();
        
        return Map.of(
            "totalProducts", totalProducts,
            "activeProducts", activeProducts,
            "totalInventoryValue", totalInventoryValue != null ? totalInventoryValue : BigDecimal.ZERO,
            "categoryDistribution", categoryStats,
            "statusDistribution", statusStats,
            "averagePriceByCategory", avgPriceByCategory
        );
    }
    
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProductsByCriteria(String category, String brand, 
                                                   Product.ProductStatus status, BigDecimal minPrice, 
                                                   BigDecimal maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findProductsByCriteria(
            category, brand, status, minPrice, maxPrice, pageable
        );
        return products.map(this::convertToDTO);
    }
    
    public List<ProductDTO> createMultipleProducts(List<ProductDTO> productDTOs) {
        
        for (ProductDTO dto : productDTOs) {
            if (dto.getSku() == null || dto.getSku().trim().isEmpty()) {
                dto.setSku(generateSku());
            }
            if (productRepository.existsBySku(dto.getSku())) {
                throw new DuplicateResourceException("Product with SKU " + dto.getSku() + " already exists");
            }
        }
        
        List<Product> products = productDTOs.stream()
                .map(dto -> {
                    Product product = convertToEntity(dto);
                    if (product.getStatus() == null) {
                        product.setStatus(Product.ProductStatus.ACTIVE);
                    }
                    return product;
                })
                .collect(Collectors.toList());
        
        List<Product> savedProducts = productRepository.saveAll(products);
        return savedProducts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setCategory(product.getCategory());
        dto.setBrand(product.getBrand());
        dto.setSku(product.getSku());
        dto.setStatus(product.getStatus());
        dto.setWeight(product.getWeight());
        dto.setImageUrl(product.getImageUrl());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }
    
    private Product convertToEntity(ProductDTO dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(dto.getCategory());
        product.setBrand(dto.getBrand());
        product.setSku(dto.getSku());
        product.setStatus(dto.getStatus());
        product.setWeight(dto.getWeight());
        product.setImageUrl(dto.getImageUrl());
        return product;
    }
    
    private String generateSku() {
        return "PRD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}