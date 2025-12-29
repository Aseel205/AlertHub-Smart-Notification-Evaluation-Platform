package com.alerthub.actionservice;

import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.enums.RunDay;
import com.alerthub.actionservice.repository.ActionRepository;
import com.alerthub.actionservice.scheduler.ActionJobScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionJobSchedulerTest {

    @Mock
    private ActionRepository actionRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private ActionJobScheduler scheduler;

    private Action validAction;

    @BeforeEach
    void setup() {
        validAction = new Action();
        validAction.setId(UUID.randomUUID());
        validAction.setEnabled(true);
        validAction.setDeleted(false);
        validAction.setRunOnTime(
                LocalTime.now().withSecond(0).withNano(0)
        );
        validAction.setRunOnDay(
                RunDay.valueOf(LocalDate.now().getDayOfWeek().name())
        );

        // Inject @Value field manually
        ReflectionTestUtils.setField(
                scheduler,
                "jobsQueue",
                "jobs-queue"
        );
    }

    @Test
    void runScheduler_sendsMatchingAction() {

        when(actionRepository.findAll())
                .thenReturn(List.of(validAction));

        scheduler.runScheduler();

        verify(kafkaTemplate)
                .send("jobs-queue", validAction.getId().toString());
    }

    @Test
    void runScheduler_doesNotSend_disabledAction() {

        validAction.setEnabled(false);

        when(actionRepository.findAll())
                .thenReturn(List.of(validAction));

        scheduler.runScheduler();

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void runScheduler_doesNotSend_deletedAction() {

        validAction.setDeleted(true);

        when(actionRepository.findAll())
                .thenReturn(List.of(validAction));

        scheduler.runScheduler();

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void runScheduler_doesNotSend_wrongTime() {

        validAction.setRunOnTime(
                validAction.getRunOnTime().plusMinutes(30)
        );

        when(actionRepository.findAll())
                .thenReturn(List.of(validAction));

        scheduler.runScheduler();

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void runScheduler_allDaysAllowed() {

        validAction.setRunOnDay(RunDay.ALL);

        when(actionRepository.findAll())
                .thenReturn(List.of(validAction));

        scheduler.runScheduler();

        verify(kafkaTemplate)
                .send("jobs-queue", validAction.getId().toString());
    }
}
