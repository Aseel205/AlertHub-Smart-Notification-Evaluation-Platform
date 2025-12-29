package com.alerthub.messageservice.service;

import com.alerthub.messageservice.dto.SmsRequest;
import com.alerthub.messageservice.kafka.LogKafkaProducer;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SmsService {

    private final LogKafkaProducer logKafkaProducer;

    @Value("${twilio.from-number}")
    private String fromNumber;

    public boolean sendSms(SmsRequest request) {

        log.info("Attempting to send SMS to {}", request.getPhone());

        try {
            Message.creator(
                    new PhoneNumber(request.getPhone()),
                    new PhoneNumber(fromNumber),
                    request.getMessage()
            ).create();

            logKafkaProducer.sendLog(
                    "sms-service | INFO | SMS sent successfully to " + request.getPhone()
            );

            return true;

        } catch (Exception e) {

            log.error("SMS sending failed due to third-party provider", e);

            // ✅ Log failure asynchronously
            logKafkaProducer.sendLog(
                    "sms-service | ERROR | SMS failed (third-party issue) for "
                            + request.getPhone() + " : " + e.getMessage()
            );

            // ❌ DO NOT throw
            return false;
        }
    }
}
