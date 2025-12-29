package com.alerthub.processorservice.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionJobDto {

    private String  actionId;

    // EMAIL or SMS
    private String actionType;

    // [[1,2],[3]]
    private List<List<Long>> condition;

    // Message text
    private String message;

    // email OR phone
    private String to;
}
