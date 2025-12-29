package com.alerthub.userservice.dto;

import lombok.Data;

@Data
public class CreateMetricRequest {

    private String name;          // e.g. "bug_10_12"
    private String label;         // enum as String (bug, help_wanted, ...)
    private int threshold;        // e.g. 10
    private int timeFrameHours;   // 1–24
}
