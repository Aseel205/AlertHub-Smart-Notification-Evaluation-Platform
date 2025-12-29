package com.alerthub.messageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogRequest {

    private String serviceName;
    private String logLevel;   // INFO / ERROR
    private String message;
}
