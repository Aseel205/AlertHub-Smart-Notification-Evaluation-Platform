package com.alerthub.metricservice.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "metric")
public class Metric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // ✅ numeric ID

    private Integer userId;

    private String name;

    @Enumerated(EnumType.STRING)
    private LabelType label;

    private Integer threshold;

    private Integer timeFrameHours;
}
