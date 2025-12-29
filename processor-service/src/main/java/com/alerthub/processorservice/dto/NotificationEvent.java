package com.alerthub.processorservice.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {

    // EMAIL or SMS
    private String type;

    // email address OR phone number
    private String to;

    // message body
    private String message;
}
