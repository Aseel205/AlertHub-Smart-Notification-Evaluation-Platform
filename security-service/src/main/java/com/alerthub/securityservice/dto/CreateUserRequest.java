package com.alerthub.securityservice.dto;

public record CreateUserRequest(
        String username,
        String password,
        String email,
        String phone
) {}
