package com.alerthub.securityservice.controller;

import com.alerthub.securityservice.dto.CreateUserRequest;
import com.alerthub.securityservice.dto.GrantRoleRequest;
import com.alerthub.securityservice.dto.RevokeRoleRequest;
import com.alerthub.securityservice.dto.UserResponse;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ✅ Create user
    @PostMapping("/users")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<UserResponse> createUser(
            @RequestBody CreateUserRequest request) {

        User saved = adminService.createUser(request);

        return ResponseEntity.ok(
                new UserResponse(
                        saved.getId(),
                        saved.getUsername(),
                        saved.getEmail(),
                        saved.isEnabled()
                )
        );
    }

    // ✅ Delete user
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {

        adminService.deleteUser(id);
        return ResponseEntity.ok("User deleted");
    }

    // ✅ Grant role
    @PostMapping("/grant")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<String> grantRole(
            @RequestBody GrantRoleRequest request) {

        adminService.grantRole(
                request.userId(),
                request.roleName()
        );

        return ResponseEntity.ok("Role granted");
    }

    // ✅ Revoke role
    @PostMapping("/revoke")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<String> revokeRole(
            @RequestBody RevokeRoleRequest request) {

        adminService.revokeRole(
                request.userId(),
                request.roleName()
        );

        return ResponseEntity.ok("Role revoked");
    }
}
