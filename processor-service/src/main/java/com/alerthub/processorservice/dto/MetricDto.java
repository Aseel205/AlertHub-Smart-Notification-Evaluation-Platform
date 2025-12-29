package com.alerthub.processorservice.dto;

import lombok.Data;

@Data
public class MetricDto {
    private Long id;
    private String label;
    private Integer threshold;
    private Integer timeFrameHours;
}
