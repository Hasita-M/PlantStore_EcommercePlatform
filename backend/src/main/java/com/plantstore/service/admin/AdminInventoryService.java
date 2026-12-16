package com.plantstore.service.admin;

import com.plantstore.dto.admin.*;
import com.plantstore.entity.Category;
import com.plantstore.entity.Product;
import com.plantstore.repository.CategoryRepository;
import com.plantstore.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminInventoryService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminInventoryService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // 1. Get all products
    public List<AdminProductResponse> getAllProducts() {

        return productRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toProductResponse)
                .toList();
    }

    // 2. Get product by ID
    public AdminProductResponse getProductById(Long id) {

        Product product = findProduct(id);

        return toProductResponse(product);
    }

    // 3. Create a new product
    @Transactional
    public AdminProductResponse createProduct(
            AdminProductRequest request) {

        if (productRepository.existsBySkuIgnoreCase(
                request.sku().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists");
        }

        Category category = findCategory(request.categoryId());

        Product product = new Product();

        applyProductRequest(product, request, category);

        Product savedProduct = productRepository.saveAndFlush(product);

        return toProductResponse(savedProduct);
    }

    // 4. Update an existing product
    @Transactional
    public AdminProductResponse updateProduct(
            Long id,
            AdminProductRequest request) {

        Product product = findProduct(id);

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(
                request.sku().trim(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists");
        }

        Category category = findCategory(request.categoryId());

        applyProductRequest(product, request, category);

        Product updatedProduct = productRepository.saveAndFlush(product);

        return toProductResponse(updatedProduct);
    }

    // 5. Update stock quantity
    @Transactional
    public AdminProductResponse updateStock(
            Long id,
            StockUpdateRequest request) {

        Product product = findProduct(id);

        product.setStockQuantity(request.stockQuantity());

        Product updatedProduct = productRepository.saveAndFlush(product);

        return toProductResponse(updatedProduct);
    }

    // 6. Get all categories
    public List<AdminCategoryResponse> getAllCategories() {

        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .map(category -> new AdminCategoryResponse(
                        category.getId(),
                        category.getName(),
                        category.getDescription()
                ))
                .toList();
    }

    // Helper: Find product
    private Product findProduct(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found: " + id));
    }

    // Helper: Find category
    private Category findCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found: " + id));
    }

    // Helper: Apply request data to entity
    private void applyProductRequest(
            Product product,
            AdminProductRequest request,
            Category category) {

        product.setCategory(category);
        product.setSku(request.sku().trim());
        product.setName(request.name().trim());
        product.setBrand(request.brand().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setImageUrl(request.imageUrl().trim());
        product.setActive(request.active());
    }

    // Helper: Convert entity to DTO
    private AdminProductResponse toProductResponse(Product product) {

        return new AdminProductResponse(
                product.getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSku(),
                product.getName(),
                product.getBrand(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}