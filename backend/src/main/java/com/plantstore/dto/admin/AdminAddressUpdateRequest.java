package com.plantstore.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminAddressUpdateRequest(

        @NotBlank
        @Size(max = 200)
        String recipientName,

        @NotBlank
        @Size(max = 255)
        String street,

        @Size(max = 50)
        String apartment,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 100)
        String province,

        @NotBlank
        @Size(max = 20)
        String postalCode,

        @NotBlank
        @Size(max = 100)
        String country,

        @Size(max = 30)
        String phone

) {
}