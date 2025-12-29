package com.alerthub.processorservice.service;

import com.alerthub.processorservice.client.MetricClient;
import com.alerthub.processorservice.dto.MetricDto;
import com.alerthub.processorservice.repository.PlatformInformationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricEvaluator {

    private final MetricClient metricClient;
    private final PlatformInformationRepository platformRepository;

    public boolean evaluate(Long metricId) {

        log.info("Evaluating metric {}", metricId);

        // 🔹 Fetch metric from Metric Service
        MetricDto metric = metricClient.getMetric(metricId);

        if (metric == null) {
            throw new IllegalArgumentException("Metric not found: " + metricId);
        }

        LocalDateTime since =
                LocalDateTime.now().minusHours(metric.getTimeFrameHours());

        long count =
                platformRepository.countByLabelAndTimestampAfter(
                        metric.getLabel(),
                        since
                );

        boolean result = count >= metric.getThreshold();

        log.info(
                "Metric {} evaluated: count={}, threshold={}, result={}",
                metricId,
                count,
                metric.getThreshold(),
                result
        );

        return result;
    }
}
