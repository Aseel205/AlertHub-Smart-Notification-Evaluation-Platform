package com.alerthub.messageservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {

    // EMAIL or SMS
    private String type;

    // phone number
    private String to;

    // SMS content
    private String message;
}
