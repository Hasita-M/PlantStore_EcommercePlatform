package com.plantstore.dto.admin;

public record AdminAddressResponse(
        Long id,
        Long customerId,
        String recipientName,
        String street,
        String apartment,
        String city,
        String province,
        String postalCode,
        String country,
        String phone,
        String addressType,
        Boolean isDefault
) {
}