package com.alerthub.userservice.dto;

public record UserDto(
        Long id,
        String username,
        String email,
        String phone
) {}
