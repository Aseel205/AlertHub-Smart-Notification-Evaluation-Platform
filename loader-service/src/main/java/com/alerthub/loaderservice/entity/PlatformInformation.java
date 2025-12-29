package com.alerthub.loaderservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Entity
@Table(name = "platform_information")
@Data
public class PlatformInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;

    private String ownerId;     // manager_id / owner_id
    private String project;
    private String tag;         // assignee / tag
    private String label;
    private String developerId; // developer_id / worker_id / employeeID

    private String taskNumber;
    private String environment;
    private String userStory;
    private String taskPoint;
    private String sprint;
}
