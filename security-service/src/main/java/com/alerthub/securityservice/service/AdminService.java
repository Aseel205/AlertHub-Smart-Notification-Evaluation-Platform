package com.alerthub.securityservice.service;

import com.alerthub.securityservice.dto.CreateUserRequest;
import com.alerthub.securityservice.entity.Role;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.entity.UserRole;
import com.alerthub.securityservice.repository.RoleRepository;
import com.alerthub.securityservice.repository.UserRepository;
import com.alerthub.securityservice.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ Create user
    @Transactional
    public User createUser(CreateUserRequest request) {

        log.info("Creating user username={}", request.username());

        if (userRepository.findByUsername(request.username()).isPresent()) {
            log.warn("Username already exists: {}", request.username());
            throw new RuntimeException("Username already exists");
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .phone(request.phone())
                .enabled(true)
                .build();

        User saved = userRepository.save(user);

        log.info("User created id={} username={}", saved.getId(), saved.getUsername());
        return saved;
    }

    // ✅ Delete user
    @Transactional
    public void deleteUser(Long userId) {

        log.info("Deleting user id={}", userId);

        if (!userRepository.existsById(userId)) {
            log.warn("Delete failed - user not found id={}", userId);
            throw new RuntimeException("User not found");
        }

        userRoleRepository.deleteAllByUserId(userId);
        userRepository.deleteById(userId);

        log.info("User deleted id={}", userId);
    }

    // ✅ Grant role
    @Transactional
    public void grantRole(Long userId, String roleName) {

        log.info("Grant role request userId={} role={}", userId, roleName);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Grant failed - user not found id={}", userId);
                    return new RuntimeException("User not found");
                });

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> {
                    log.warn("Grant failed - role not found role={}", roleName);
                    return new RuntimeException("Role not found");
                });

        boolean exists = userRoleRepository.existsByUserAndRole(user, role);
        log.info("Role existence check userId={} role={} exists={}",
                userId, roleName, exists);

        if (exists) {
            log.warn("Grant skipped - role already assigned userId={} role={}", userId, roleName);
            throw new RuntimeException(
                    "Role '" + roleName + "' already assigned to user"
            );
        }

        userRoleRepository.save(
                UserRole.builder()
                        .user(user)
                        .role(role)
                        .build()
        );

        log.info("Role granted successfully userId={} role={}", userId, roleName);
    }

    // ✅ Revoke role
    @Transactional
    public void revokeRole(Long userId, String roleName) {

        log.info("Revoke role request userId={} role={}", userId, roleName);

        int deleted =
                userRoleRepository.deleteByUserIdAndRoleName(userId, roleName);

        log.info("Revoke result userId={} role={} deletedRows={}",
                userId, roleName, deleted);

        if (deleted == 0) {
            log.warn("Revoke failed - role not assigned userId={} role={}", userId, roleName);
            throw new RuntimeException(
                    "Role '" + roleName + "' not assigned to user"
            );
        }

        log.info("Role revoked successfully userId={} role={}", userId, roleName);
    }
}
