package com.flowforge.backend.user.dto;

import java.time.LocalDateTime;

// Never return the password or password hash in an API response.
public record RegisterResponse(
        Long id,
        String name,
        String email,
        LocalDateTime createdAt
) {}