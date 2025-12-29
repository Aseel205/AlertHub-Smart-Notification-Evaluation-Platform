package com.alerthub.userservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class JwtUtil {

    private final SecretKey key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 🔐 Validate token
    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 🔍 Extract username (from subject)
    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    // 🔍 Extract userId
    public Long extractUserId(String token) {
        return parse(token).get("userId", Long.class);
    }

    // 🔍 Extract permissions (NULL SAFE)
    public Set<String> extractPermissions(String token) {
        List<String> perms = parse(token).get("permissions", List.class);
        return perms == null ? new HashSet<>() : new HashSet<>(perms);
    }

    // 🔍 Extract admin flag
    public boolean extractIsAdmin(String token) {
        Boolean admin = parse(token).get("admin", Boolean.class);
        return admin != null && admin;
    }

    // 🔍 Build AuthenticatedUser (FINAL)
    public AuthenticatedUser extractUser(String token) {
        return new AuthenticatedUser(
                extractUserId(token),
                extractUsername(token),
                extractPermissions(token),
                extractIsAdmin(token)
        );
    }

    // 🔍 Internal JWT parsing
    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
