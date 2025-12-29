package com.alerthub.userservice.dto;

import java.util.List;
import java.util.UUID;

public record CreateActionRequest(
        String name,
        String actionType,
        String runOnTime,
        String runOnDay,
        String message,
        String to,
        boolean isEnabled,
        List<List<Integer>> condition
) {}