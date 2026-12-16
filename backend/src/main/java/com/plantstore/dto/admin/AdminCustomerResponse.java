package com.plantstore.dto.admin;

import java.time.LocalDateTime;

public record AdminCustomerResponse(

        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}