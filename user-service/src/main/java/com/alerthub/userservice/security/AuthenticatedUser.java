package com.alerthub.userservice.security;

import java.util.Set;

public record AuthenticatedUser(
        Long userId,
        String username,
        Set<String> permissions,
        boolean admin
) {}




