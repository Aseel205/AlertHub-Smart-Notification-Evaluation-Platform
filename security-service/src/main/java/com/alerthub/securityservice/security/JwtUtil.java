package com.alerthub.securityservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;
    }

    // 🔐 Create token
    public String generateToken(
            Long userId,
            String username,
            boolean admin,
            Set<String> permissions
    ) {
        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .claim("permissions", permissions)
                .claim("admin", admin)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        return getClaims(token).get("userId", Long.class);
    }

    public boolean extractAdmin(String token) {
        Boolean admin = getClaims(token).get("admin", Boolean.class);
        return admin != null && admin;
    }

    public Set<String> extractPermissions(String token) {
        List<String> perms = getClaims(token).get("permissions", List.class);
        return perms == null ? new HashSet<>() : new HashSet<>(perms);
    }

    public boolean isTokenValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationTime() {
        return System.currentTimeMillis() + expirationMs;
    }

}
