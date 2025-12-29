package com.alerthub.processorservice;

import com.alerthub.processorservice.dto.ActionJobDto;
import com.alerthub.processorservice.dto.NotificationEvent;
import com.alerthub.processorservice.kafka.LogProducer;
import com.alerthub.processorservice.kafka.NotificationProducer;
import com.alerthub.processorservice.service.ConditionEvaluator;
import com.alerthub.processorservice.service.ProcessorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessorServicePipelineTest {

    @Mock
    private ConditionEvaluator conditionEvaluator;

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private LogProducer logProducer;

    @InjectMocks
    private ProcessorService processorService;

    // ---------------------------------------------------------
    // 1️⃣ EMAIL pipeline – condition met
    // ---------------------------------------------------------
    @Test
    void shouldProduceEmailNotificationAndLog_whenConditionMet() {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(10L)
                .actionType("EMAIL")
                .to("manager@email.com")
                .message("Email notification")
                .condition(List.of(List.of(1L)))
                .build();

        when(conditionEvaluator.evaluate(job.getCondition()))
                .thenReturn(true);

        ArgumentCaptor<NotificationEvent> eventCaptor =
                ArgumentCaptor.forClass(NotificationEvent.class);

        processorService.process(job);

        verify(notificationProducer).send(eventCaptor.capture());

        NotificationEvent event = eventCaptor.getValue();

        assertThat(event.getType()).isEqualTo("EMAIL");
        assertThat(event.getTo()).isEqualTo("manager@email.com");
        assertThat(event.getMessage()).isEqualTo("Email notification");

        verify(logProducer, atLeastOnce())
                .info(eq("processor-service"), contains("Started processing"));

        verify(logProducer, atLeastOnce())
                .info(eq("processor-service"), contains("Notification"));
    }

    // ---------------------------------------------------------
    // 2️⃣ SMS pipeline – condition met
    // ---------------------------------------------------------
    @Test
    void shouldProduceSmsNotificationAndLog_whenConditionMet() {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(String.valueOf(20L))
                .actionType("SMS")
                .to("0509999999")
                .message("SMS notification")
                .condition(List.of(List.of(2L)))
                .build();

        when(conditionEvaluator.evaluate(job.getCondition()))
                .thenReturn(true);

        ArgumentCaptor<NotificationEvent> eventCaptor =
                ArgumentCaptor.forClass(NotificationEvent.class);

        processorService.process(job);

        verify(notificationProducer).send(eventCaptor.capture());

        NotificationEvent event = eventCaptor.getValue();

        assertThat(event.getType()).isEqualTo("SMS");
        assertThat(event.getTo()).isEqualTo("0509999999");
        assertThat(event.getMessage()).isEqualTo("SMS notification");

        verify(logProducer, atLeastOnce())
                .info(eq("processor-service"), contains("Notification"));
    }

    // ---------------------------------------------------------
    // 3️⃣ Condition NOT met – no notification
    // ---------------------------------------------------------
    @Test
    void shouldNotProduceNotification_whenConditionNotMet() {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(String.valueOf(30L))
                .actionType("EMAIL")
                .to("nobody@email.com")
                .message("Should not be sent")
                .condition(List.of(List.of(3L)))
                .build();

        when(conditionEvaluator.evaluate(job.getCondition()))
                .thenReturn(false);

        processorService.process(job);

        verify(notificationProducer, never()).send(any());

        verify(logProducer, atLeastOnce())
                .info(eq("processor-service"), contains("Conditions not met"));
    }

    // ---------------------------------------------------------
    // 4️⃣ Logging pipeline – logs always sent
    // ---------------------------------------------------------
    @Test
    void shouldAlwaysProduceLogs_regardlessOfOutcome() {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(String.valueOf(40L))
                .actionType("EMAIL")
                .to("log@test.com")
                .message("Logging test")
                .condition(List.of(List.of(4L)))
                .build();

        when(conditionEvaluator.evaluate(job.getCondition()))
                .thenReturn(false);

        processorService.process(job);

        verify(logProducer, atLeastOnce())
                .info(eq("processor-service"), anyString());
    }

    // ---------------------------------------------------------
    // 5️⃣ No exceptions should escape the pipeline
    // ---------------------------------------------------------
    @Test
    void shouldNotThrowException_duringProcessing() {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(String.valueOf(50L))
                .actionType("EMAIL")
                .to("safe@test.com")
                .message("Safe execution")
                .condition(List.of(List.of(5L)))
                .build();

        when(conditionEvaluator.evaluate(job.getCondition()))
                .thenReturn(true);

        assertThatCode(() -> processorService.process(job))
                .doesNotThrowAnyException();
    }
}
