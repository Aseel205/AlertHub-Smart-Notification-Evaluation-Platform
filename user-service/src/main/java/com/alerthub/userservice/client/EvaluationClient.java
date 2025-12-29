package com.alerthub.userservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class EvaluationClient {

    private final WebClient webClient;

    @Value("${services.evaluation.base-url}")
    private String evaluationServiceUrl;

    // 1️⃣ Count tasks by label
    public long countByLabel(String label, int sinceDays) {
        return webClient.get()
                .uri(evaluationServiceUrl +
                                "/evaluation/label/{label}/count?sinceDays={since}",
                        label, sinceDays)
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    // 2️⃣ Count tasks by developer
    public long countByDeveloper(String developerId, int sinceDays) {
        return webClient.get()
                .uri(evaluationServiceUrl +
                                "/evaluation/developer/{id}/count?sinceDays={since}",
                        developerId, sinceDays)
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    // 3️⃣ Count tasks by developer + label
    public long countByDeveloperAndLabel(
            String developerId,
            String label,
            int sinceDays
    ) {
        return webClient.get()
                .uri(evaluationServiceUrl +
                                "/evaluation/developer/{id}/label/{label}/count?sinceDays={since}",
                        developerId, label, sinceDays)
                .retrieve()
                .bodyToMono(Long.class)
                .block();
    }

    // 4️⃣ Productivity score
    public double productivityScore(String developerId, int sinceDays) {
        return webClient.get()
                .uri(evaluationServiceUrl +
                                "/evaluation/developer/{id}/productivity?sinceDays={since}",
                        developerId, sinceDays)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }

    public Object getProductivity(Long developerId, int sinceDays) {
        return webClient.get()
                .uri(evaluationServiceUrl +
                                "/evaluation/developer/{id}/productivity?sinceDays={since}",
                        developerId, sinceDays)
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }
}
