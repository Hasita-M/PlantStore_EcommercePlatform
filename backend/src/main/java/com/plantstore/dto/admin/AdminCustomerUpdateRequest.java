package com.plantstore.dto.admin;

import jakarta.validation.constraints.*;

public record AdminCustomerUpdateRequest(

        @NotBlank
        @Size(max = 100)
        String firstName,

        @NotBlank
        @Size(max = 100)
        String lastName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @Size(max = 30)
        String phone

) {}