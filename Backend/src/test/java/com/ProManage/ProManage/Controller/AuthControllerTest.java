package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Dto.AuthDtos;
import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Enums.SystemRole;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthenticationManager authenticationManager;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("test-secret-key-at-least-32-bytes-long-123456", 60_000L, new ObjectMapper());
        authController = new AuthController(userRepository, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest("Alex", "Alex@Example.com", "secret123", null);
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        ResponseEntity<?> res = authController.register(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        AuthDtos.AuthResponse body = (AuthDtos.AuthResponse) res.getBody();
        assertNotNull(body);
        assertNotNull(body.getToken());
        assertEquals("alex@example.com", body.getUser().getEmail());
        assertEquals(SystemRole.USER, body.getUser().getRole());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest("Alex", "alex@example.com", "secret123", null);
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(true);

        ResponseEntity<?> res = authController.register(req);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void loginRejectsInvalidCredentials() {
        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest("alex@example.com", "wrong");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        ResponseEntity<?> res = authController.login(req);
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        User user = User.builder()
                .id(1L)
                .name("Alex")
                .email("alex@example.com")
                .password(passwordEncoder.encode("secret123"))
                .role(SystemRole.USER)
                .build();

        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest("alex@example.com", "secret123");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("alex@example.com", "secret123"));
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(user));

        ResponseEntity<?> res = authController.login(req);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        AuthDtos.AuthResponse body = (AuthDtos.AuthResponse) res.getBody();
        assertNotNull(body);
        assertTrue(jwtService.isTokenValid(body.getToken(), "alex@example.com"));
    }
}
