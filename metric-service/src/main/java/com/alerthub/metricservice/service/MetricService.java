package com.alerthub.metricservice.service;

import com.alerthub.metricservice.dto.CreateMetricRequest;
import com.alerthub.metricservice.model.Metric;
import com.alerthub.metricservice.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MetricService {

    private final MetricRepository metricRepository;

    public Metric createMetric(Integer userId, CreateMetricRequest request) {
        Metric metric = new Metric();
        metric.setUserId(userId);
        metric.setName(request.getName());
        metric.setLabel(request.getLabel());
        metric.setThreshold(request.getThreshold());
        metric.setTimeFrameHours(request.getTimeFrameHours());
        return metricRepository.save(metric);
    }

    public List<Metric> getAllMetrics() {
        return metricRepository.findAll();
    }

    public Metric getMetricById(Long id) {
        return metricRepository.findById(id).orElse(null);
    }

    public void deleteMetric(Long id) {
        metricRepository.deleteById(id);
    }

    // ✅ NEW: get metrics per user
    public List<Metric> getMetricsByUser(Integer userId) {
        return metricRepository.findByUserId(userId);
    }


    public Metric updateMetric(Long id, CreateMetricRequest request) {

        Metric metric = metricRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Metric not found with id " + id)
                );

        metric.setName(request.getName());
        metric.setLabel(request.getLabel());
        metric.setThreshold(request.getThreshold());
        metric.setTimeFrameHours(request.getTimeFrameHours());

        return metricRepository.save(metric);
    }








}
