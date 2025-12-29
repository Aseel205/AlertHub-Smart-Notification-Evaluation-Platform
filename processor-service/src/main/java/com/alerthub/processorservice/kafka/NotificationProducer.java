package com.alerthub.processorservice.kafka;

import com.alerthub.processorservice.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    @Value("${kafka.topics.notifications}")
    private String notificationsTopic;

    public void send(NotificationEvent event) {

        kafkaTemplate.send(notificationsTopic, event);

        log.info(
                "Notification produced | type={} | to={}",
                event.getType(),
                event.getTo()
        );
    }
}
