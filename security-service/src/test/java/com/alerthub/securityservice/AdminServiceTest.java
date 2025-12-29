package com.alerthub.securityservice;

import com.alerthub.securityservice.dto.CreateUserRequest;
import com.alerthub.securityservice.entity.Role;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.entity.UserRole;
import com.alerthub.securityservice.repository.RoleRepository;
import com.alerthub.securityservice.repository.UserRepository;
import com.alerthub.securityservice.repository.UserRoleRepository;
import com.alerthub.securityservice.service.AdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock UserRoleRepository userRoleRepository;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    @Test
    void createUser_success() {
        CreateUserRequest req =
                new CreateUserRequest("user", "pass", "a@b.com", "050");

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass"))
                .thenReturn("hashed");
        when(userRepository.save(any(User.class)))
                .thenAnswer(i -> i.getArgument(0));

        User user = adminService.createUser(req);

        assertEquals("user", user.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_usernameExists() {
        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class,
                () -> adminService.createUser(
                        new CreateUserRequest("user", "p", "e", "p")));
    }

    @Test
    void deleteUser_success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        adminService.deleteUser(1L);

        verify(userRoleRepository).deleteAllByUserId(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_notFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> adminService.deleteUser(1L));
    }

    @Test
    void grantRole_success() {
        User user = User.builder().id(1L).build();
        Role role = Role.builder().name("read").build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(roleRepository.findByName("read"))
                .thenReturn(Optional.of(role));
        when(userRoleRepository.existsByUserAndRole(user, role))
                .thenReturn(false);

        adminService.grantRole(1L, "read");

        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void revokeRole_notAssigned() {
        when(userRoleRepository.deleteByUserIdAndRoleName(1L, "read"))
                .thenReturn(0);

        assertThrows(RuntimeException.class,
                () -> adminService.revokeRole(1L, "read"));
    }
}
