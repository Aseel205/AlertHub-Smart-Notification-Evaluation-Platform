package com.alerthub.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EvaluationResultResponse {
    private String metric;
    private Object value;
    private String unit;
}
