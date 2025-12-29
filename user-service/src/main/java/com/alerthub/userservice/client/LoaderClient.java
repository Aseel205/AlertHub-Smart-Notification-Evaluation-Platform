package com.alerthub.userservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class LoaderClient {

    private final WebClient webClient;

    @Value("${services.loader.base-url}")
    private String loaderServiceUrl;

    public void triggerScan() {
        webClient.post()
                .uri(loaderServiceUrl + "/loader/scan")
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}
