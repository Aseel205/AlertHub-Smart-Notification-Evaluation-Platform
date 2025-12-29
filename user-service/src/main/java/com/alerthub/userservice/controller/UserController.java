package com.alerthub.userservice.controller;

import com.alerthub.userservice.client.LoaderClient;
import com.alerthub.userservice.client.SecurityClient;
import com.alerthub.userservice.dto.UserDto;
import com.alerthub.userservice.security.AuthenticatedUser;
import com.alerthub.userservice.security.AuthorizationService;
import com.alerthub.userservice.service.SecurityUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthorizationService authorizationService;
    private final LoaderClient loaderClient;
    private final SecurityUserService securityUserService; // ✅ ADD THIS


    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        return ResponseEntity.ok(
                securityUserService.getUserById(user.userId())
        );
    }

    @PostMapping("/scan")
    public ResponseEntity<?> triggerScan() {

        authorizationService.require("triggerScan");

        loaderClient.triggerScan();

        return ResponseEntity.ok(
                Map.of(
                        "status", "STARTED",
                        "message", "Scan triggered successfully",
                        "triggeredAt", LocalDateTime.now().toString()
                )
        );
    }
}
