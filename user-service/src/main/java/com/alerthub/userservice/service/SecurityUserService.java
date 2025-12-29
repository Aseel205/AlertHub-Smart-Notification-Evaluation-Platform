package com.alerthub.userservice.service;

import com.alerthub.userservice.dto.UserDto;
import com.alerthub.userservice.securitydb.SecurityUserJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SecurityUserService {

    private final SecurityUserJdbcRepository repository;

    public UserDto getUserById(Long userId) {
        return repository.findById(userId);
    }
}
