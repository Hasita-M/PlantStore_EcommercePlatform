package com.plantstore.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminProductResponse(

        Long id,
        Long categoryId,
        String categoryName,
        String sku,
        String name,
        String brand,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String imageUrl,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}