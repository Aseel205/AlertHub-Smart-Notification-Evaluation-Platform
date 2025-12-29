package com.alerthub.processorservice.service;

import com.alerthub.processorservice.dto.ActionJobDto;
import com.alerthub.processorservice.dto.NotificationEvent;
import com.alerthub.processorservice.kafka.LogProducer;
import com.alerthub.processorservice.kafka.NotificationProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessorService {

    private final ConditionEvaluator conditionEvaluator;
    private final NotificationProducer notificationProducer;
    private final LogProducer logProducer;

    public void process(ActionJobDto job) {

        log.info("Processing action job id={}", job.getActionId());

        logProducer.info(
                "processor-service",
                "Started processing action job " + job.getActionId()
        );

        boolean shouldTrigger =
                conditionEvaluator.evaluate(job.getCondition());

        if (!shouldTrigger) {

            log.info("Conditions NOT met for action {}", job.getActionId());

            logProducer.info(
                    "processor-service",
                    "Conditions not met for action " + job.getActionId()
            );

            return;
        }

        NotificationEvent event = NotificationEvent.builder()
                .type(job.getActionType())
                .to(job.getTo())
                .message(job.getMessage())
                .build();

        notificationProducer.send(event);

        log.info("Action {} triggered successfully", job.getActionId());

        logProducer.info(
                "processor-service",
                "Notification sent for action " + job.getActionId()
                        + " type=" + job.getActionType()
        );
    }
}
