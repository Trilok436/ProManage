package com.ProManage.ProManage.Security;

import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Enums.SystemRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-at-least-32-bytes-long-123456";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void generateAndValidateToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000L, objectMapper);
        User user = User.builder()
                .id(1L)
                .name("Alex Smith")
                .email("alex@example.com")
                .role(SystemRole.USER)
                .build();

        String token = jwtService.generateToken(user);
        assertNotNull(token);
        assertEquals("alex@example.com", jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, "alex@example.com"));
        assertFalse(jwtService.isTokenValid(token, "other@example.com"));
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000L, objectMapper);
        User user = User.builder()
                .id(1L)
                .name("Alex Smith")
                .email("alex@example.com")
                .role(SystemRole.USER)
                .build();

        String token = jwtService.generateToken(user);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertNull(jwtService.extractEmail(tampered));
        assertFalse(jwtService.isTokenValid(tampered, "alex@example.com"));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService expiredJwtService = new JwtService(SECRET, -10_000L, objectMapper);
        User user = User.builder()
                .id(1L)
                .name("Alex Smith")
                .email("alex@example.com")
                .role(SystemRole.USER)
                .build();

        String token = expiredJwtService.generateToken(user);
        assertNull(expiredJwtService.extractEmail(token));
        assertFalse(expiredJwtService.isTokenValid(token, "alex@example.com"));
    }
}
