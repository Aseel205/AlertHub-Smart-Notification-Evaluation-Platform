package com.alerthub.senderemail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SenderEmailServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SenderEmailServiceApplication.class, args);
    }
}