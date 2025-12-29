package com.alerthub.senderemail.kafka;

import com.alerthub.senderemail.dto.EmailRequest;
import com.alerthub.senderemail.dto.NotificationEvent;
import com.alerthub.senderemail.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "spring.kafka.enabled",
        havingValue = "true"
)
public class EmailConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "${kafka.topics.notifications}",
            groupId = "email-service"
    )
    public void consume(NotificationEvent event) {

        // ✅ FILTER: only EMAIL messages
        if (!"EMAIL".equalsIgnoreCase(event.getType())) {
            return;
        }

        log.info("Received EMAIL event from Kafka: {}", event);

        EmailRequest request = new EmailRequest();
        request.setTo(event.getTo());
        request.setSubject("AlertHub Notification");
        request.setMessage(event.getMessage());

        emailService.sendEmail(request);
    }
}
