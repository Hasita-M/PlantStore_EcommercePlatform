package com.plantstore.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminOrderResponse(

        Long id,
        String orderNumber,
        Long customerId,
        String customerName,
        String customerEmail,
        BigDecimal subtotal,
        BigDecimal totalAmount,
        String orderStatus,
        String paymentStatus,
        LocalDateTime createdAt

) {}