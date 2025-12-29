package com.alerthub.processorservice.kafka;

import com.alerthub.processorservice.dto.ActionJobDto;
import com.alerthub.processorservice.service.ProcessorService;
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
public class ActionJobConsumer {

    private final ProcessorService processorService;

    @KafkaListener(
            topics = "${kafka.topics.jobs}",
            groupId = "processor-service"
    )
    public void consume(ActionJobDto job) {

        log.info("Received action job: {}", job);

        processorService.process(job);
    }
}
