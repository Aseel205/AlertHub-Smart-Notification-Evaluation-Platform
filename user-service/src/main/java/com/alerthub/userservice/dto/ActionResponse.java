package com.alerthub.userservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ActionResponse(
        UUID id,
        String name,
        String actionType,
        boolean isEnabled,
        boolean isDeleted,
        LocalDateTime lastRun
) {}