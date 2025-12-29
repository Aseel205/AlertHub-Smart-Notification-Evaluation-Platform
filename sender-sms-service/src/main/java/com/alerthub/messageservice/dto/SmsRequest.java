package com.alerthub.messageservice.dto;

import lombok.Data;

@Data
public class SmsRequest {
    private String phone;
    private String message;

    public SmsRequest(String phone, String message) {
        this.phone = phone ;
        this.message = message ;
    }

    public SmsRequest() {

    }
}




