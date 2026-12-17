package com.plantstore.controller.admin;

import com.plantstore.dto.admin.AdminOrderResponse;
import com.plantstore.dto.admin.AdminOrderDetailResponse;
import com.plantstore.service.admin.AdminSalesService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminSalesController {

    private final AdminSalesService salesService;

    public AdminSalesController(
            AdminSalesService salesService) {

        this.salesService = salesService;
    }

    // 1. Get sales records with optional filters
    @GetMapping
    public List<AdminOrderResponse> getAllOrders(

            @RequestParam(required = false)
            Long customerId,

            @RequestParam(required = false)
            Long productId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return salesService.getAllOrders(
                customerId,
                productId,
                startDate,
                endDate);
    }

    // 2. Get order details
    @GetMapping("/{id}")
    public AdminOrderDetailResponse getOrderDetails(
            @PathVariable Long id) {

        return salesService.getOrderDetails(id);
    }
}