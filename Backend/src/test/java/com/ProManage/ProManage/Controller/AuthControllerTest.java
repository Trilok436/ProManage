package com.ProManage.ProManage.Controller;

import com.ProManage.ProManage.Dto.AuthDtos;
import com.ProManage.ProManage.Entity.PasswordResetToken;
import com.ProManage.ProManage.Entity.User;
import com.ProManage.ProManage.Enums.SystemRole;
import com.ProManage.ProManage.Repository.PasswordResetTokenRepository;
import com.ProManage.ProManage.Repository.UserRepository;
import com.ProManage.ProManage.Security.JwtService;
import com.ProManage.ProManage.Service.MailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetTokenRepository resetTokenRepository;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private MailService mailService;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("test-secret-key-at-least-32-bytes-long-123456", 60_000L, new ObjectMapper());
        authController = new AuthController(
                userRepository,
                resetTokenRepository,
                passwordEncoder,
                jwtService,
                authenticationManager,
                mailService
        );
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest("Alex", "Alex@Example.com", "secret123", null);
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.empty());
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
        User existing = User.builder().id(1L).email("alex@example.com").password("hashed").build();
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest("Alex", "alex@example.com", "secret123", null);
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(existing));

        ResponseEntity<?> res = authController.register(req);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void loginHandlesNullStoredPasswordGracefully() {
        User legacyUser = User.builder()
                .id(1L)
                .name("Legacy")
                .email("legacy@example.com")
                .password(null)
                .role(SystemRole.USER)
                .build();
        when(userRepository.findByEmail("legacy@example.com")).thenReturn(Optional.of(legacyUser));

        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest("legacy@example.com", "anypass");
        ResponseEntity<?> res = authController.login(req);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        verifyNoInteractions(authenticationManager);
    }

    @Test
    void loginRejectsNullSubmittedPassword() {
        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest("alex@example.com", null);
        ResponseEntity<?> res = authController.login(req);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        verifyNoInteractions(authenticationManager);
    }

    @Test
    void loginRejectsInvalidCredentials() {
        User user = User.builder()
                .id(1L)
                .email("alex@example.com")
                .password(passwordEncoder.encode("secret123"))
                .role(SystemRole.USER)
                .build();
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest("alex@example.com", "wrong");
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

    @Test
    void forgotAndResetPasswordUpdatesNullPassword() {
        User user = User.builder()
                .id(1L)
                .name("Legacy")
                .email("legacy@example.com")
                .password(null)
                .role(SystemRole.USER)
                .build();

        when(userRepository.findByEmail("legacy@example.com")).thenReturn(Optional.of(user));
        ResponseEntity<?> forgotRes = authController.forgotPassword(new AuthDtos.ForgotPasswordRequest("legacy@example.com"));
        assertEquals(HttpStatus.OK, forgotRes.getStatusCode());

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokenRepository).save(tokenCaptor.capture());
        verify(mailService).sendPasswordResetMail(eq("legacy@example.com"), contains("/reset-password?token="));

        PasswordResetToken savedToken = tokenCaptor.getValue();
        when(resetTokenRepository.findByToken(savedToken.getToken())).thenReturn(Optional.of(savedToken));

        ResponseEntity<?> resetRes = authController.resetPassword(
                new AuthDtos.ResetPasswordRequest(savedToken.getToken(), "newSecret123")
        );
        assertEquals(HttpStatus.OK, resetRes.getStatusCode());
        assertNotNull(user.getPassword());
        assertTrue(passwordEncoder.matches("newSecret123", user.getPassword()));
        assertTrue(savedToken.isUsed());
    }

    @Test
    void resetPasswordRejectsExpiredToken() {
        User user = User.builder().id(1L).email("alex@example.com").role(SystemRole.USER).build();
        PasswordResetToken expired = PasswordResetToken.builder()
                .token("expired-token")
                .user(user)
                .expiresAt(LocalDateTime.now().minusMinutes(5))
                .used(false)
                .build();
        when(resetTokenRepository.findByToken("expired-token")).thenReturn(Optional.of(expired));

        ResponseEntity<?> res = authController.resetPassword(
                new AuthDtos.ResetPasswordRequest("expired-token", "newSecret123")
        );
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("This reset link is invalid or has expired.", ((Map<?, ?>) res.getBody()).get("message"));
    }
}
