package com.alerthub.userservice.dto;

import lombok.Data;

@Data
public class MetricResponse {

    private Long id;              // ✅ numeric
    private Integer userId;        // ✅ match entity
    private String name;
    private String label;
    private Integer threshold;
    private Integer timeFrameHours;
}
