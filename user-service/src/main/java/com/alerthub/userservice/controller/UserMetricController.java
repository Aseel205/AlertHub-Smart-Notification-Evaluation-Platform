package com.alerthub.userservice.controller;

import com.alerthub.userservice.client.MetricClient;
import com.alerthub.userservice.dto.CreateMetricRequest;
import com.alerthub.userservice.dto.MetricResponse;
import com.alerthub.userservice.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/metrics")
@RequiredArgsConstructor
public class UserMetricController {

    private final MetricClient metricClient;
    private final AuthorizationService authorizationService;

    @PostMapping
    public ResponseEntity<MetricResponse> createMetric(
            @RequestBody CreateMetricRequest request
    ) {

        MetricResponse response = metricClient.createMetric(request);

        return ResponseEntity.ok(response);
    }


    @GetMapping
    public ResponseEntity<List<MetricResponse>> getMyMetrics() {

      //  authorizationService.require("read");

        return ResponseEntity.ok(metricClient.getMyMetrics());
    }

    @GetMapping("/{metricId}")
    public ResponseEntity<MetricResponse> getMetricById(
            @PathVariable Long metricId
    ) {
       // authorizationService.require("read");

        return ResponseEntity.ok(metricClient.getMetricById(metricId));
    }


    @PutMapping("/{metricId}")
    public ResponseEntity<MetricResponse> updateMetric(
            @PathVariable Long metricId,
            @RequestBody CreateMetricRequest request
    ) {
       // authorizationService.require("updateMetric");
        return ResponseEntity.ok(metricClient.updateMetric(metricId, request));
    }

    @DeleteMapping("/{metricId}")
    public ResponseEntity<Void> deleteMetric(@PathVariable Long metricId) {
       // authorizationService.require("deleteMetric");
        metricClient.deleteMetric(metricId);
        return ResponseEntity.noContent().build();
    }

}
