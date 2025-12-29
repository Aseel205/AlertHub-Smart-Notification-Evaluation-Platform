package com.alerthub.userservice.security;

import com.alerthub.userservice.exception.ForbiddenException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {

    public void require(String permission) {
        AuthenticatedUser user = currentUser();

        if (user.admin()) {
            return; // admin bypass
        }

        if (!user.permissions().contains(permission)) {
            throw new ForbiddenException("Missing permission: " + permission);
        }
    }

    public AuthenticatedUser currentUser() {
        return (AuthenticatedUser)
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getPrincipal();
    }
}
