package com.alerthub.securityservice.service;

import com.alerthub.securityservice.dto.LoginRequest;
import com.alerthub.securityservice.dto.LoginResponse;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.repository.UserRepository;
import com.alerthub.securityservice.repository.UserRoleRepository;
import com.alerthub.securityservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<String> permissions = authentication.getAuthorities()
                .stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toSet());

        boolean admin = userRoleRepository
                .existsByUserIdAndRoleId(user.getId(), 1L);

        String token = jwtUtil.generateToken(
                user.getId(),
                user.getUsername(),
                admin,
                permissions
        );

        long expiresAt = jwtUtil.getExpirationTime();
        long expiresInSeconds =
                (expiresAt - System.currentTimeMillis()) / 1000;

        return new LoginResponse(
                token,
                user.getUsername(),
                permissions.stream().toList(),
                expiresAt,
                expiresInSeconds
        );
    }
}

