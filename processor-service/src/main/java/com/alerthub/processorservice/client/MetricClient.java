package com.alerthub.processorservice.client;

import com.alerthub.processorservice.dto.MetricDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class MetricClient {

    private final WebClient webClient;

    @Value("${services.metric.base-url}")
    private String metricServiceUrl;

    public MetricDto getMetric(Long metricId) {
        return webClient.get()
                .uri(metricServiceUrl + "/metrics/" + metricId)
                .retrieve()
                .bodyToMono(MetricDto.class)
                .block();
    }
}
