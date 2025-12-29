package com.alerthub.actionservice.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ActionJobDto {

    private UUID actionId;
    private String actionType;
    private String to;
    private String message;

    // ✅ MUST match Processor
    private List<List<Long>> condition;
}
