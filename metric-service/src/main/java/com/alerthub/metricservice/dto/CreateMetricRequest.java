package com.alerthub.metricservice.dto;

import com.alerthub.metricservice.model.LabelType;
import lombok.Data;

@Data
public class CreateMetricRequest {
    private String name;
    private LabelType label;
    private Integer threshold;
    private Integer timeFrameHours;

    public CreateMetricRequest(String bug1012, String bug, int i, int i1) {
        this.name = bug1012 ;
        this.label = LabelType.BUG ;
        this.threshold = i ;
        this.timeFrameHours = i1 ;

    }
}
