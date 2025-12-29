package com.alerthub.securityservice.config;

import com.alerthub.securityservice.entity.Role;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.entity.UserRole;
import com.alerthub.securityservice.repository.RoleRepository;
import com.alerthub.securityservice.repository.UserRepository;
import com.alerthub.securityservice.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {

            // 1️⃣ Define all roles in the system
            List<String> roles = List.of(
                    "admin",
                    "createAction",
                    "updateAction",
                    "deleteAction",
                    "createMetric",
                    "updateMetric",
                    "deleteMetric",
                    "triggerScan",
                    "triggerProcess",
                    "triggerEvaluation",
                    "read"
            );

            // 2️⃣ Insert roles if missing
            Map<String, Role> roleMap = new HashMap<>();
            for (String roleName : roles) {
                Role role = roleRepository.findByName(roleName)
                        .orElseGet(() ->
                                roleRepository.save(
                                        Role.builder().name(roleName).build()
                                )
                        );
                roleMap.put(roleName, role);
            }

            // 3️⃣ Create admin user if missing
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() ->
                            userRepository.save(
                                    User.builder()
                                            .username("admin")
                                            .password(passwordEncoder.encode("admin1234"))
                                            .email("admin@gmail.com")
                                            .phone("0529619926")
                                            .enabled(true)
                                            .build()
                            )
                    );

            // 4️⃣ Assign ADMIN role to admin user
            Role adminRole = roleMap.get("admin");

            if (!userRoleRepository.existsByUserAndRole(admin, adminRole)) {
                userRoleRepository.save(
                        UserRole.builder()
                                .user(admin)
                                .role(adminRole)
                                .build()
                );
            }
        };
    }
}