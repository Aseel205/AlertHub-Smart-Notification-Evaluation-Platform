package com.alerthub.senderemail.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {

    // EMAIL or SMS
    private String type;

    // email address
    private String to;

    // email body
    private String message;
}
