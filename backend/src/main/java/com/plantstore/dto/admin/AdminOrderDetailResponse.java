package com.plantstore.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminOrderDetailResponse(

        Long id,
        String orderNumber,
        Long customerId,
        String customerName,
        String customerEmail,

        BigDecimal subtotal,
        BigDecimal totalAmount,

        String orderStatus,
        String paymentStatus,

        String shippingName,
        String shippingStreet,
        String shippingApartment,
        String shippingCity,
        String shippingProvince,
        String shippingPostalCode,
        String shippingCountry,
        String shippingPhone,

        String billingAddress,

        LocalDateTime createdAt,

        List<AdminOrderItemResponse> items

) {}