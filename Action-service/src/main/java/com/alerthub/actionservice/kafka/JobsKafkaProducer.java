package com.alerthub.actionservice.kafka;

import com.alerthub.actionservice.dto.ActionJobDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobsKafkaProducer {

    private final KafkaTemplate<String, ActionJobDto> kafkaTemplate;

    @Value("${kafka.topics.jobs}")
    private String jobsTopic;

    public void send(ActionJobDto job) {
        kafkaTemplate.send(jobsTopic, job);
        log.info("📤 Job sent to jobs-queue | actionId={}", job.getActionId());
    }
}
