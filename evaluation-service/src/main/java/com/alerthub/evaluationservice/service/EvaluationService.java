package com.alerthub.evaluationservice.service;

import com.alerthub.evaluationservice.dto.NotificationEvent;
import com.alerthub.evaluationservice.kafka.NotificationProducer;
import com.alerthub.evaluationservice.repository.PlatformInformationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final PlatformInformationRepository repository;
    private final NotificationProducer notificationProducer;

    private static final int BUG_ALERT_THRESHOLD = 5;
    private static final double PRODUCTIVITY_ALERT_THRESHOLD = 1.0;

    // =====================================================
    // 1️⃣ Tasks count for developer
    // =====================================================
    public int countTasksForDeveloper(String developerId, int sinceDays) {
        LocalDateTime since = LocalDateTime.now().minusDays(sinceDays);
        return repository
                .findByDeveloperIdAndTimestampAfter(developerId, since)
                .size();
    }

    // =====================================================
    // 2️⃣ Tasks count by label (with alert)
    // =====================================================
    public int countTasksByLabel(String label, int sinceDays) {
        LocalDateTime since = LocalDateTime.now().minusDays(sinceDays);
        int count = repository
                .findByLabelAndTimestampAfter(label, since)
                .size();

        // 🚨 ALERT RULE: too many bugs
        if ("bug".equalsIgnoreCase(label) && count > BUG_ALERT_THRESHOLD) {
            notificationProducer.send(
                    new NotificationEvent(
                            "EMAIL",
                            "High bug count detected",
                            "Bug count=" + count + " in last " + sinceDays + " days"
                    )
            );
        }

        return count;
    }

    // =====================================================
    // 3️⃣ Tasks count by developer + label
    // =====================================================
    public int countTasksForDeveloperAndLabel(
            String developerId,
            String label,
            int sinceDays
    ) {
        LocalDateTime since = LocalDateTime.now().minusDays(sinceDays);
        return repository
                .findByDeveloperIdAndLabelAndTimestampAfter(developerId, label, since)
                .size();
    }

    // =====================================================
    // 4️⃣ Developer with MOST label occurrences
    // =====================================================
    public Map<String, Object> findDeveloperWithMostLabel(
            String label,
            int sinceDays
    ) {
        LocalDateTime since = LocalDateTime.now().minusDays(sinceDays);
        List<?> records = repository.findByLabelAndTimestampAfter(label, since);

        Map<String, Integer> counter = new HashMap<>();

        records.forEach(r -> {
            var info = (com.alerthub.evaluationservice.entity.PlatformInformation) r;
            counter.merge(info.getDeveloperId(), 1, Integer::sum);
        });

        // ✅ Handle empty result explicitly (IMPORTANT)
        if (counter.isEmpty()) {
            return Map.of(
                    "label", label,
                    "developerId", "N/A",
                    "count", 0,
                    "sinceDays", sinceDays
            );
        }

        String topDeveloper = null;
        int max = 0;

        for (var entry : counter.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                topDeveloper = entry.getKey();
            }
        }

        return Map.of(
                "label", label,
                "developerId", topDeveloper,
                "count", max,
                "sinceDays", sinceDays
        );
    }

    // =====================================================
    // 5️⃣ Label aggregation for developer
    // =====================================================
    public Map<String, Integer> aggregateLabelsForDeveloper(
            String developerId,
            int sinceDays
    ) {
        LocalDateTime since = LocalDateTime.now().minusDays(sinceDays);
        var records =
                repository.findByDeveloperIdAndTimestampAfter(developerId, since);

        Map<String, Integer> aggregation = new HashMap<>();
        records.forEach(r ->
                aggregation.merge(r.getLabel(), 1, Integer::sum)
        );

        return aggregation;
    }

    // =====================================================
    // 6️⃣ Productivity score (with alert)
    // =====================================================
    public double productivityScore(String developerId, int sinceDays) {
        int tasks = countTasksForDeveloper(developerId, sinceDays);
        double score = tasks / (double) sinceDays;

        // 🚨 ALERT RULE: low productivity
        if (score < PRODUCTIVITY_ALERT_THRESHOLD) {
            notificationProducer.send(
                    new NotificationEvent(
                            "EMAIL",
                            "Low productivity detected",
                            "Developer=" + developerId +
                                    ", score=" + score +
                                    ", days=" + sinceDays
                    )
            );
        }

        return score;
    }
}
