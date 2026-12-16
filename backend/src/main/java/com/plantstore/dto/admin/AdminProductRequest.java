package com.plantstore.dto.admin;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AdminProductRequest(

        @NotNull
        @Positive
        Long categoryId,

        @NotBlank
        @Size(max = 50)
        String sku,

        @NotBlank
        @Size(max = 200)
        String name,

        @NotBlank
        @Size(max = 100)
        String brand,

        @NotBlank
        String description,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull
        @PositiveOrZero
        Integer stockQuantity,

        @NotBlank
        @Size(max = 500)
        String imageUrl,

        @NotNull
        Boolean active

) {}