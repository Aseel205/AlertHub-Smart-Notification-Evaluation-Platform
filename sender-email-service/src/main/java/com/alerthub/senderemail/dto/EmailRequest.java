package com.alerthub.senderemail.dto;

import lombok.Data;


@Data   // this annotation for lombok
public class EmailRequest {
    private String to;
    private String subject;
    private String message;
}