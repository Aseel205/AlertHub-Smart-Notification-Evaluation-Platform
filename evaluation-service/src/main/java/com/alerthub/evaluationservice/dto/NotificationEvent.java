package com.alerthub.evaluationservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {

    private String type;    // EMAIL
    private String to;      // manager email
    private String message; // body
}
