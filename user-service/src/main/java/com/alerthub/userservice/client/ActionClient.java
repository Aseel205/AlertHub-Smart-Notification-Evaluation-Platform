package com.alerthub.userservice.client;

import com.alerthub.userservice.dto.ActionResponse;
import com.alerthub.userservice.dto.CreateActionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ActionClient {

    private final WebClient webClient;

    @Value("${services.action.base-url}")
    private String actionServiceUrl;

    public ActionResponse createAction(CreateActionRequest request) {
        return webClient.post()
                .uri(actionServiceUrl + "/actions")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ActionResponse.class)
                .block();
    }

    public ActionResponse updateAction(UUID actionId, CreateActionRequest request) {
        return webClient.put()
                .uri(actionServiceUrl + "/actions/" + actionId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ActionResponse.class)
                .block();
    }

    public void deleteAction(UUID actionId) {
        webClient.delete()
                .uri(actionServiceUrl + "/actions/" + actionId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public ActionResponse getActionById(UUID actionId) {
        return webClient.get()
                .uri(actionServiceUrl + "/actions/" + actionId)
                .retrieve()
                .bodyToMono(ActionResponse.class)
                .block();
    }

    public List<ActionResponse> getAllActions() {
        return webClient.get()
                .uri(actionServiceUrl + "/actions")
                .retrieve()
                .bodyToFlux(ActionResponse.class)
                .collectList()
                .block();
    }

    public ActionResponse enable(UUID actionId) {
        return webClient.put()
                .uri(actionServiceUrl + "/actions/" + actionId + "/enable")
                .retrieve()
                .bodyToMono(ActionResponse.class)
                .block();
    }

    public ActionResponse disable(UUID actionId) {
        return webClient.put()
                .uri(actionServiceUrl + "/actions/" + actionId + "/disable")
                .retrieve()
                .bodyToMono(ActionResponse.class)
                .block();
    }
}
