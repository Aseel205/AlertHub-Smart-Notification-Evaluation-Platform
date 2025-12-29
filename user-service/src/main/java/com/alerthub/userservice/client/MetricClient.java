package com.alerthub.userservice.client;

import com.alerthub.userservice.dto.CreateMetricRequest;
import com.alerthub.userservice.dto.MetricResponse;
import com.alerthub.userservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static org.springframework.security.core.context.SecurityContextHolder.getContext;

@Component
@RequiredArgsConstructor
public class MetricClient {

    private final WebClient webClient;

    @Value("${services.metric.base-url}")
    private String metricServiceUrl;

    public MetricResponse createMetric(CreateMetricRequest request) {

        AuthenticatedUser user =
                (AuthenticatedUser) getContext()
                        .getAuthentication()
                        .getPrincipal();

        return webClient.post()
                .uri(metricServiceUrl + "/metrics")
                .header("X-User-Id", String.valueOf(user.userId()))
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MetricResponse.class)
                .block();
    }


    public List<MetricResponse> getMyMetrics() {

        return webClient.get()
                .uri(metricServiceUrl + "/metrics") // ✅ CORRECT
                .retrieve()
                .bodyToFlux(MetricResponse.class)
                .collectList()
                .block();
    }

    public MetricResponse getMetricById(Long metricId) {
        return webClient.get()
                .uri(metricServiceUrl + "/metrics/" + metricId)
                .retrieve()
                .bodyToMono(MetricResponse.class)
                .block();
    }


    public MetricResponse updateMetric(Long metricId, CreateMetricRequest request) {
        return webClient.put()
                .uri(metricServiceUrl + "/metrics/" + metricId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MetricResponse.class)
                .block();
    }

    public void deleteMetric(Long metricId) {
        webClient.delete()
                .uri(metricServiceUrl + "/metrics/" + metricId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }




}
