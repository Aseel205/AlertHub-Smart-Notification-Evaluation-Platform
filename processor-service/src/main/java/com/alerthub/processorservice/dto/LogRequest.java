package com.alerthub.processorservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class LogRequest {
    private String serviceName;
    private String logLevel;
    private String message;
    private String timestamp;

}
