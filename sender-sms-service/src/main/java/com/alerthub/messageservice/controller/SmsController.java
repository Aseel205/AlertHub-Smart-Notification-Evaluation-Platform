package com.alerthub.messageservice.controller;

import com.alerthub.messageservice.dto.SmsRequest;
import com.alerthub.messageservice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sms")
@RequiredArgsConstructor
@Slf4j
public class SmsController {

    private final SmsService smsService;

    @PostMapping("/send")
    public ResponseEntity<String> sendSms(@RequestBody SmsRequest request) {

        log.info("HTTP SMS request received for {}", request.getPhone());

        // Fire-and-forget (same logic as Email)
        smsService.sendSms(request);

        return ResponseEntity.ok("SMS request accepted");
    }
}
