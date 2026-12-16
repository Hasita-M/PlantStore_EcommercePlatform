package com.plantstore.controller.admin;

import com.plantstore.dto.admin.*;
import com.plantstore.service.admin.AdminInventoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminInventoryController {

    private final AdminInventoryService inventoryService;

    public AdminInventoryController(
            AdminInventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    // 1. Get all products
    @GetMapping("/products")
    public List<AdminProductResponse> getAllProducts() {

        return inventoryService.getAllProducts();
    }

    // 2. Get product by ID
    @GetMapping("/products/{id}")
    public AdminProductResponse getProductById(
            @PathVariable Long id) {

        return inventoryService.getProductById(id);
    }

    // 3. Create a new product
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductResponse createProduct(
            @Valid @RequestBody AdminProductRequest request) {

        return inventoryService.createProduct(request);
    }

    // 4. Update an existing product
    @PutMapping("/products/{id}")
    public AdminProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody AdminProductRequest request) {

        return inventoryService.updateProduct(id, request);
    }

    // 5. Update stock quantity
    @PatchMapping("/products/{id}/stock")
    public AdminProductResponse updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {

        return inventoryService.updateStock(id, request);
    }

    // 6. Get all categories
    @GetMapping("/categories")
    public List<AdminCategoryResponse> getAllCategories() {

        return inventoryService.getAllCategories();
    }
}