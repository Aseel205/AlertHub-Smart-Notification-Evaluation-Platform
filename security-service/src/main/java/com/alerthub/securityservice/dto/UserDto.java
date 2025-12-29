package com.alerthub.securityservice.dto;

public record UserDto(
        Long id,
        String username,
        String email,
        String phone
) {}
