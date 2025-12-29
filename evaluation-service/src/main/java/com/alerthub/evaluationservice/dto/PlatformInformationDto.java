package com.alerthub.evaluationservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlatformInformationDto {

    private LocalDateTime timestamp;
    private String ownerId;
    private String project;
    private String tag;
    private String label;
    private String developerId;
    private String taskNumber;
    private String environment;
    private String userStory;
    private String taskPoint;
    private String sprint;
}
