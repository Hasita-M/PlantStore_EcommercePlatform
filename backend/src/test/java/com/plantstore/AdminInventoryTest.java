package com.plantstore;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminInventoryTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Admin can view all products
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewProducts() throws Exception {

        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // Test 2: Admin can view a product
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewProductById() throws Exception {

        mockMvc.perform(get("/api/admin/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    // Test 3: Admin can view categories
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewCategories() throws Exception {

        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // Test 4: Admin can create a product
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateProduct() throws Exception {

        String requestBody = """
                {
                    "categoryId": 1,
                    "sku": "ADMIN-TEST-001",
                    "name": "Test Plant",
                    "brand": "Test Brand",
                    "description": "Admin integration test",
                    "price": 19.99,
                    "stockQuantity": 20,
                    "imageUrl": "/images/test.jpg",
                    "active": true
                }
                """;

        mockMvc.perform(post("/api/admin/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Plant"))
                .andExpect(jsonPath("$.stockQuantity").value(20));
    }

    // Test 5: Admin can update product information
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpdateProduct() throws Exception {

        String requestBody = """
                {
                    "categoryId": 1,
                    "sku": "ADMIN-UPDATE-001",
                    "name": "Updated Plant",
                    "brand": "Updated Brand",
                    "description": "Updated product description",
                    "price": 29.99,
                    "stockQuantity": 30,
                    "imageUrl": "/images/updated.jpg",
                    "active": true
                }
                """;

        mockMvc.perform(put("/api/admin/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Plant"))
                .andExpect(jsonPath("$.price").value(29.99));
    }

    // Test 6: Admin can update stock
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpdateStock() throws Exception {

        mockMvc.perform(patch("/api/admin/products/1/stock")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "stockQuantity": 50
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(50));

        mockMvc.perform(get("/api/admin/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(50));
    }

    // Test 7: Negative stock is rejected
    @Test
    @WithMockUser(roles = "ADMIN")
    void negativeStockIsRejected() throws Exception {

        mockMvc.perform(patch("/api/admin/products/1/stock")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "stockQuantity": -10
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // Test 8: Product does not exist
    @Test
    @WithMockUser(roles = "ADMIN")
    void productNotFound() throws Exception {

        mockMvc.perform(get("/api/admin/products/999999"))
                .andExpect(status().isNotFound());
    }

    // Test 9: Customer cannot access admin API
    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotAccessAdminAPI() throws Exception {

        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isForbidden());
    }

    // Test 10: Guest cannot access admin API
    @Test
    void guestCannotAccessAdminAPI() throws Exception {

        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isUnauthorized());
    }
}