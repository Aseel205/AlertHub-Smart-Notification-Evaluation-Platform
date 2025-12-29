package com.alerthub.processorservice.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LogProducer {

    @Value("${kafka.topics.logs}")
    private String logTopic;

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void info(String service, String message) {
        kafkaTemplate.send(
                logTopic,
                "INFO | " + service + " | " + message
        );
    }

    public void error(String service, String message) {
        kafkaTemplate.send(
                logTopic,
                "ERROR | " + service + " | " + message
        );
    }
}
