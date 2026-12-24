package com.hospital.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.hospital.auth.dto.request.RegisterRequest;
import com.hospital.auth.dto.response.AuthTokenResponse;
import com.hospital.auth.entity.UserAccount;
import com.hospital.auth.entity.UserRole;
import com.hospital.auth.repository.UserAccountRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    private static final String SECRET = "test-signing-key-that-is-at-least-32-characters-long";

    @Mock
    private UserAccountRepository userAccountRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userAccountRepository, passwordEncoder, SECRET);
    }

    @Test
    void registrationCreatesPatientAccountAndIssuesVerifiableHs256Token() {
        when(userAccountRepository.existsByEmailIgnoreCase("patient@example.com")).thenReturn(false);
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount account = invocation.getArgument(0);
            ReflectionTestUtils.setField(account, "id", UUID.randomUUID());
            return account;
        });

        AuthTokenResponse response = authService.register(
                new RegisterRequest(" Patient@Example.com ", "strong-password"));
        ArgumentCaptor<UserAccount> accountCaptor = ArgumentCaptor.forClass(UserAccount.class);
        org.mockito.Mockito.verify(userAccountRepository).save(accountCaptor.capture());

        SecretKey key = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(response.accessToken()).getPayload();
        assertEquals("patient@example.com", claims.getSubject());
        assertEquals(List.of("PATIENT"), claims.get("roles", List.class));
        assertEquals("PATIENT", response.role());
        assertTrue(passwordEncoder.matches("strong-password", accountCaptor.getValue().getPasswordHash()));
    }
}
