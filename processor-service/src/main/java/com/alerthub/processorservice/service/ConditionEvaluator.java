package com.alerthub.processorservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConditionEvaluator {

    private final MetricEvaluator metricEvaluator;

    public boolean evaluate(List<List<Long>> condition) {

        log.info("Evaluating condition {}", condition);

        // OR groups
        for (List<Long> andGroup : condition) {

            boolean groupResult = true;

            // AND metrics
            for (Long metricId : andGroup) {
                boolean metricResult =
                        metricEvaluator.evaluate(metricId);

                if (!metricResult) {
                    groupResult = false;
                    break;
                }
            }

            // If one OR-group succeeds → condition is true
            if (groupResult) {
                return true;
            }
        }

        return false;
    }
}
