package com.alerthub.logservice.kafka;

import com.alerthub.logservice.model.LogEntry;
import com.alerthub.logservice.service.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LogKafkaConsumer {

    private final LogService logService;

    @KafkaListener(
            topics = "${kafka.topics.logs}",
            groupId = "log-service"
    )
    public void consume(String message) {

        log.info("📥 Received log message from Kafka: {}", message);

        try {
            // Expected format: LEVEL | SERVICE | MESSAGE
            String[] parts = message.split("\\|", 3);

            LogEntry entry = new LogEntry();
            entry.setLogLevel(parts[0].trim());
            entry.setServiceName(parts.length > 1 ? parts[1].trim() : "unknown");
            entry.setMessage(parts.length > 2 ? parts[2].trim() : message);

            logService.save(entry);

        } catch (Exception e) {
            log.error("❌ Failed to parse log message: {}", message, e);
        }
    }
}
