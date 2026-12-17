package com.plantstore.dto.admin;

public record AdminPaymentMethodResponse(
        Long id,
        Long customerId,
        String cardholderName,
        String cardType,
        String cardLastFour,
        Integer expiryMonth,
        Integer expiryYear,
        Boolean isDefault
) {
}