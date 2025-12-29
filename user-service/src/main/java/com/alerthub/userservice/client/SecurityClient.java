package com.alerthub.userservice.client;

import com.alerthub.userservice.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class SecurityClient {

    private final WebClient webClient;

    @Value("${services.security.base-url}")
    private String securityServiceUrl;

    public UserDto getUserById(Long userId) {
        return webClient.get()
                .uri(securityServiceUrl + "/internal/users/" + userId)
                .retrieve()
                .bodyToMono(UserDto.class)
                .block();
    }
}
