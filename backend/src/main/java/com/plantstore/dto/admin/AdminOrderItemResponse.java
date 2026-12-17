package com.plantstore.dto.admin;

import java.math.BigDecimal;

public record AdminOrderItemResponse(

        Long id,
        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal

) {}