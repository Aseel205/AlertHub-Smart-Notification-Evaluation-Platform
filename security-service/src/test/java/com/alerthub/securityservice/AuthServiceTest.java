package com.alerthub.securityservice;

import com.alerthub.securityservice.dto.LoginRequest;
import com.alerthub.securityservice.dto.LoginResponse;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.repository.UserRepository;
import com.alerthub.securityservice.repository.UserRoleRepository;
import com.alerthub.securityservice.security.JwtUtil;
import com.alerthub.securityservice.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock JwtUtil jwtUtil;
    @Mock UserRepository userRepository;
    @Mock UserRoleRepository userRoleRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_success() {

        LoginRequest request = new LoginRequest("user", "pass");

        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any()))
                .thenReturn(auth);

        Collection authorities =
                List.of(new SimpleGrantedAuthority("read"));
        when(auth.getAuthorities()).thenReturn(authorities);

        User user = User.builder()
                .id(1L)
                .username("user")
                .build();

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(userRoleRepository.existsByUserIdAndRoleId(1L, 1L))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                anyLong(),
                anyString(),
                anyBoolean(),
                anySet()
        )).thenReturn("jwt-token");

        when(jwtUtil.getExpirationTime())
                .thenReturn(3600L);

        LoginResponse response = authService.login(request);

        assertEquals("jwt-token", response.token());
        assertTrue(response.roles().contains("read"));
        assertEquals(3600L, response.expiresAt());
    }

    @Test
    void login_userNotFound() {

        when(authenticationManager.authenticate(any()))
                .thenReturn(mock(Authentication.class));

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> authService.login(
                        new LoginRequest("user", "pass")));
    }
}
