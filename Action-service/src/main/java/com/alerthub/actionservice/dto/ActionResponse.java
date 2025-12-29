package com.alerthub.actionservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ActionResponse(
        UUID id,
        String ownerId,
        String name,
        String actionType,
        boolean isEnabled,
        boolean isDeleted,
        LocalDateTime lastRun
) {}