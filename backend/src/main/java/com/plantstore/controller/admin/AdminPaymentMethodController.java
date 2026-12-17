package com.plantstore.controller.admin;

import com.plantstore.dto.admin.AdminPaymentMethodResponse;
import com.plantstore.dto.admin.AdminPaymentMethodUpdateRequest;
import com.plantstore.service.AdminPaymentMethodService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers/{customerId}/payment-methods")
public class AdminPaymentMethodController {

    private final AdminPaymentMethodService paymentMethodService;

    public AdminPaymentMethodController(
            AdminPaymentMethodService paymentMethodService
    ) {
        this.paymentMethodService = paymentMethodService;
    }

    @GetMapping
    public List<AdminPaymentMethodResponse> getPaymentMethods(
            @PathVariable Long customerId
    ) {
        return paymentMethodService.getPaymentMethods(customerId);
    }

    @PutMapping("/{paymentMethodId}")
    public AdminPaymentMethodResponse updatePaymentMethod(
            @PathVariable Long customerId,
            @PathVariable Long paymentMethodId,
            @Valid @RequestBody AdminPaymentMethodUpdateRequest request
    ) {
        return paymentMethodService.updatePaymentMethod(
                customerId,
                paymentMethodId,
                request
        );
    }
}