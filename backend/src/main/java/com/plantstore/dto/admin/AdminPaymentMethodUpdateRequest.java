package com.plantstore.dto.admin;

import jakarta.validation.constraints.*;

public record AdminPaymentMethodUpdateRequest(

        @NotBlank
        @Size(max = 200)
        String cardholderName,

        @NotBlank
        @Size(max = 30)
        String cardType,

        @NotBlank
        @Pattern(regexp = "[0-9]{4}")
        String cardLastFour,

        @NotNull
        @Min(1)
        @Max(12)
        Integer expiryMonth,

        @NotNull
        @Min(2000)
        @Max(2100)
        Integer expiryYear
) {
}