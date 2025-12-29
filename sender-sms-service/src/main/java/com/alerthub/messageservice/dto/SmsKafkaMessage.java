package com.alerthub.messageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsKafkaMessage implements Serializable {

    private String phone;     // destination phone number
    private String message;   // SMS content
}
