package com.alerthub.securityservice.dto;

public record UserResponse(
        Long id,
        String username,
        String email,
        boolean enabled
) {}
