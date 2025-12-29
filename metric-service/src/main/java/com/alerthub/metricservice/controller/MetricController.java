package com.alerthub.metricservice.controller;

import com.alerthub.metricservice.dto.ApiResponse;
import com.alerthub.metricservice.dto.CreateMetricRequest;
import com.alerthub.metricservice.model.Metric;
import com.alerthub.metricservice.service.MetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricController {

    private final MetricService metricService;

    @PostMapping
    public ResponseEntity<Metric> create(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestBody CreateMetricRequest request
    ) {
        Metric metric = metricService.createMetric(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(metric);
    }

    // ✅ GET ALL
    @GetMapping
    public ResponseEntity<List<Metric>> getAll() {
        return ResponseEntity.ok(metricService.getAllMetrics());
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Metric> getById(@PathVariable Long id) {
        return ResponseEntity.ok(metricService.getMetricById(id));
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        metricService.deleteMetric(id);
        return ResponseEntity.ok(
                new ApiResponse("Metric deleted successfully")
        );
    }

    // ✅ NEW: GET METRICS BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Metric>> getByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(metricService.getMetricsByUser(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Metric> update(
            @PathVariable Long id,
            @RequestBody CreateMetricRequest request
    ) {
        Metric updated = metricService.updateMetric(id, request);
        return ResponseEntity.ok(updated);
    }



}
