package com.alerthub.messageservice.kafka;

import com.alerthub.messageservice.dto.NotificationEvent;
import com.alerthub.messageservice.dto.SmsRequest;
import com.alerthub.messageservice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SmsKafkaConsumer {

    private final SmsService smsService;

    @KafkaListener(
            topics = "${kafka.topics.notifications}",
            groupId = "sms-service"
    )
    public void consume(NotificationEvent event) {

        // ✅ FILTER: only SMS messages
        if (!"SMS".equalsIgnoreCase(event.getType())) {
            return;
        }

        log.info("Kafka SMS event received: {}", event);

        SmsRequest request = new SmsRequest(
                event.getTo(),
                event.getMessage()
        );

        smsService.sendSms(request);
    }
}