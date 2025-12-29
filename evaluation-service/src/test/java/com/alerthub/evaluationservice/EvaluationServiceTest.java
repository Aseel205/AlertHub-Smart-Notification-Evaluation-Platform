package com.alerthub.evaluationservice;

import com.alerthub.evaluationservice.dto.NotificationEvent;
import com.alerthub.evaluationservice.entity.PlatformInformation;
import com.alerthub.evaluationservice.kafka.NotificationProducer;
import com.alerthub.evaluationservice.repository.PlatformInformationRepository;
import com.alerthub.evaluationservice.service.EvaluationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluationServiceTest {

    @Mock
    private PlatformInformationRepository repository;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private EvaluationService evaluationService;

    @Test
    void countTasksForDeveloper_returnsCorrectCount() {
        when(repository.findByDeveloperIdAndTimestampAfter(any(), any()))
                .thenReturn(List.of(new PlatformInformation(), new PlatformInformation()));

        int count = evaluationService.countTasksForDeveloper("dev1", 7);

        assertEquals(2, count);
    }

    @Test
    void countTasksByLabel_triggersBugAlert() {
        when(repository.findByLabelAndTimestampAfter(eq("bug"), any()))
                .thenReturn(List.of(
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation()
                ));

        int count = evaluationService.countTasksByLabel("bug", 3);

        assertEquals(6, count);
        verify(notificationProducer).send(any(NotificationEvent.class));
    }

    @Test
    void countTasksForDeveloperAndLabel_returnsCorrectCount() {
        when(repository.findByDeveloperIdAndLabelAndTimestampAfter(any(), any(), any()))
                .thenReturn(List.of(new PlatformInformation()));

        int count = evaluationService
                .countTasksForDeveloperAndLabel("dev1", "bug", 5);

        assertEquals(1, count);
    }

    @Test
    void findDeveloperWithMostLabel_returnsTopDeveloper() {
        PlatformInformation p1 = new PlatformInformation();
        p1.setDeveloperId("dev1");

        PlatformInformation p2 = new PlatformInformation();
        p2.setDeveloperId("dev1");

        PlatformInformation p3 = new PlatformInformation();
        p3.setDeveloperId("dev2");

        when(repository.findByLabelAndTimestampAfter(any(), any()))
                .thenReturn(List.of(p1, p2, p3));

        Map<String, Object> result =
                evaluationService.findDeveloperWithMostLabel("bug", 7);

        assertEquals("dev1", result.get("developerId"));
        assertEquals(2, result.get("count"));
    }

    @Test
    void aggregateLabelsForDeveloper_returnsAggregation() {
        PlatformInformation p1 = new PlatformInformation();
        p1.setLabel("bug");

        PlatformInformation p2 = new PlatformInformation();
        p2.setLabel("feature");

        PlatformInformation p3 = new PlatformInformation();
        p3.setLabel("bug");

        when(repository.findByDeveloperIdAndTimestampAfter(any(), any()))
                .thenReturn(List.of(p1, p2, p3));

        Map<String, Integer> result =
                evaluationService.aggregateLabelsForDeveloper("dev1", 10);

        assertEquals(2, result.get("bug"));
        assertEquals(1, result.get("feature"));
    }

    @Test
    void productivityScore_triggersLowProductivityAlert() {
        when(repository.findByDeveloperIdAndTimestampAfter(any(), any()))
                .thenReturn(List.of(new PlatformInformation())); // 1 task

        double score = evaluationService.productivityScore("dev1", 5);

        assertTrue(score < 1.0);
        verify(notificationProducer).send(any(NotificationEvent.class));
    }

    @Test
    void countTasksByLabel_bugBelowThreshold_noAlert() {

        when(repository.findByLabelAndTimestampAfter(eq("bug"), any()))
                .thenReturn(List.of(
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation()
                )); // count = 3 (< 5)

        int count = evaluationService.countTasksByLabel("bug", 7);

        assertEquals(3, count);
        verify(notificationProducer, never()).send(any());
    }

    @Test
    void countTasksByLabel_nonBugLabel_noAlert() {

        when(repository.findByLabelAndTimestampAfter(eq("feature"), any()))
                .thenReturn(List.of(
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation()
                ));

        int count = evaluationService.countTasksByLabel("feature", 3);

        assertEquals(6, count);
        verify(notificationProducer, never()).send(any());
    }

    @Test
    void productivityScore_highProductivity_noAlert() {

        when(repository.findByDeveloperIdAndTimestampAfter(any(), any()))
                .thenReturn(List.of(
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation(),
                        new PlatformInformation()
                )); // 5 tasks / 2 days = 2.5

        double score = evaluationService.productivityScore("dev1", 2);

        assertTrue(score >= 1.0);
        verify(notificationProducer, never()).send(any());
    }

    @Test
    void findDeveloperWithMostLabel_noRecords() {

        when(repository.findByLabelAndTimestampAfter(any(), any()))
                .thenReturn(List.of());

        Map<String, Object> result =
                evaluationService.findDeveloperWithMostLabel("bug", 5);

        assertEquals("N/A", result.get("developerId"));
        assertEquals(0, result.get("count"));
    }
}
