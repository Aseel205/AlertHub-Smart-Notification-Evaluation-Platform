package com.alerthub.logservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "logs")
public class LogEntry {

    @Id
    private String id;          // _id in MongoDB

    private LocalDateTime timestamp;
    private String serviceName;
    private String logLevel;
    private String message;
}
