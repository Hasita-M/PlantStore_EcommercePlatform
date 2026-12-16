package com.plantstore.controller.admin;

import com.plantstore.dto.admin.AdminCustomerResponse;
import com.plantstore.dto.admin.AdminCustomerUpdateRequest;
import com.plantstore.service.admin.AdminCustomerService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    public AdminCustomerController(
            AdminCustomerService customerService) {

        this.customerService = customerService;
    }

    // 1. Get all customers
    @GetMapping
    public List<AdminCustomerResponse> getAllCustomers() {

        return customerService.getAllCustomers();
    }

    // 2. Get customer by ID
    @GetMapping("/{id}")
    public AdminCustomerResponse getCustomerById(
            @PathVariable Long id) {

        return customerService.getCustomerById(id);
    }

    // 3. Update customer information
    @PutMapping("/{id}")
    public AdminCustomerResponse updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody AdminCustomerUpdateRequest request) {

        return customerService.updateCustomer(id, request);
    }
}