package com.alerthub.evaluationservice.kafka;

import com.alerthub.evaluationservice.dto.NotificationEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String NOTIFICATIONS_QUEUE = "notifications-queue";

    public void send(NotificationEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            log.info("📤 Sending notification to notifications-queue");
            log.info("➡ Payload: {}", payload);

            kafkaTemplate.send(NOTIFICATIONS_QUEUE, payload);

            log.info("✅ Notification sent to notifications-queue");

        } catch (Exception e) {
            log.error("❌ Failed to send notification", e);
            throw new RuntimeException(e);
        }
    }
}

