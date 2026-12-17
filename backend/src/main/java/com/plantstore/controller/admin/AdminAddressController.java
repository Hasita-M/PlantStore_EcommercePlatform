package com.plantstore.controller.admin;

import com.plantstore.dto.admin.AdminAddressResponse;
import com.plantstore.dto.admin.AdminAddressUpdateRequest;
import com.plantstore.service.AdminAddressService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers/{customerId}/addresses")
public class AdminAddressController {

    private final AdminAddressService adminAddressService;

    public AdminAddressController(
            AdminAddressService adminAddressService
    ) {
        this.adminAddressService = adminAddressService;
    }

    @GetMapping
    public List<AdminAddressResponse> getShippingAddresses(
            @PathVariable Long customerId
    ) {
        return adminAddressService
                .getShippingAddresses(customerId);
    }

    @PutMapping("/{addressId}")
    public AdminAddressResponse updateShippingAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId,
            @Valid @RequestBody AdminAddressUpdateRequest request
    ) {
        return adminAddressService.updateShippingAddress(
                customerId,
                addressId,
                request
        );
    }
}