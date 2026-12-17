package com.plantstore.admin;

import com.plantstore.model.Customer;
import com.plantstore.model.Role;
import com.plantstore.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminCustomerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer customer;
    private Customer secondCustomer;
    private Customer admin;

    // Create temporary test data
    @BeforeEach
    void setUp() {

        customer = createCustomer("John", Role.CUSTOMER);

        secondCustomer = createCustomer(
                "Alice", Role.CUSTOMER);

        admin = createCustomer("Admin", Role.ADMIN);
    }

    private Customer createCustomer(
            String firstName, Role role) {

        Customer newCustomer = new Customer();

        newCustomer.setFirstName(firstName);
        newCustomer.setLastName("Test");
        newCustomer.setEmail(
                UUID.randomUUID() + "@example.com");
        newCustomer.setPasswordHash("test-only-placeholder");
        newCustomer.setPhone("4035550100");
        newCustomer.setRole(role);

        return customerRepository.saveAndFlush(newCustomer);
    }

    // Test 1: Admin can view customers
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewCustomers() throws Exception {

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath(
                        "$[?(@.role == 'ADMIN')]").isEmpty());
    }

    // Test 2: Admin can view customer details
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewCustomerDetails() throws Exception {

        mockMvc.perform(get(
                        "/api/admin/customers/{id}",
                        customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    // Test 3: Admin can update customer information
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpdateCustomer() throws Exception {

        String newEmail = UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "firstName": "Updated",
                    "lastName": "Customer",
                    "email": "%s",
                    "phone": "4035550200"
                }
                """.formatted(newEmail);

        mockMvc.perform(put(
                        "/api/admin/customers/{id}",
                        customer.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.email").value(newEmail))
                .andExpect(jsonPath("$.phone").value("4035550200"));

        mockMvc.perform(get(
                        "/api/admin/customers/{id}",
                        customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(newEmail));
    }

    // Test 4: Duplicate email is rejected
    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateEmailIsRejected() throws Exception {

        String requestBody = """
                {
                    "firstName": "John",
                    "lastName": "Test",
                    "email": "%s",
                    "phone": "4035550100"
                }
                """.formatted(secondCustomer.getEmail());

        mockMvc.perform(put(
                        "/api/admin/customers/{id}",
                        customer.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    // Test 5: Invalid email is rejected
    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidEmailIsRejected() throws Exception {

        String requestBody = """
                {
                    "firstName": "John",
                    "lastName": "Test",
                    "email": "invalid-email",
                    "phone": "4035550100"
                }
                """;

        mockMvc.perform(put(
                        "/api/admin/customers/{id}",
                        customer.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 6: Customer does not exist
    @Test
    @WithMockUser(roles = "ADMIN")
    void customerNotFound() throws Exception {

        mockMvc.perform(get("/api/admin/customers/{id}",
                        Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    // Test 7: Admin accounts cannot be viewed as customers
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminAccountIsExcluded() throws Exception {

        mockMvc.perform(get(
                        "/api/admin/customers/{id}",
                        admin.getId()))
                .andExpect(status().isNotFound());
    }

    // Test 8: Customer cannot access admin API
    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotAccessAdminAPI() throws Exception {

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isForbidden());
    }

    // Test 9: Guest cannot access admin API
    @Test
    void guestCannotAccessAdminAPI() throws Exception {

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isUnauthorized());
    }
}