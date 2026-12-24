package com.hospital.auth.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.auth.dto.request.LoginRequest;
import com.hospital.auth.dto.request.RegisterRequest;
import com.hospital.auth.dto.response.AuthTokenResponse;
import com.hospital.auth.entity.UserAccount;
import com.hospital.auth.entity.UserRole;
import com.hospital.auth.exception.EmailAlreadyRegisteredException;
import com.hospital.auth.exception.InvalidCredentialsException;
import com.hospital.auth.repository.UserAccountRepository;
import io.jsonwebtoken.Jwts;

@Service
public class AuthService {
    private static final long TOKEN_VALIDITY_HOURS = 12;

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey signingKey;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${security.jwt.secret}") String secret) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.signingKey = new SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Transactional
    public AuthTokenResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        UserAccount account = userAccountRepository.save(
                new UserAccount(email, passwordEncoder.encode(request.password()), UserRole.PATIENT));
        return createToken(account);
    }

    @Transactional
    public UserAccount createStaffAccount(String email, String password, UserRole role) {
        if (role != UserRole.DOCTOR && role != UserRole.RECEPTIONIST) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Only doctor or receptionist accounts can be provisioned");
        }
        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException();
        }
        return userAccountRepository.save(
                new UserAccount(normalizedEmail, passwordEncoder.encode(password), role));
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(LoginRequest request) {
        UserAccount account = userAccountRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return createToken(account);
    }

    private AuthTokenResponse createToken(UserAccount account) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(TOKEN_VALIDITY_HOURS, ChronoUnit.HOURS);
        String token = Jwts.builder()
                .subject(account.getEmail())
                .claim("userId", account.getId().toString())
                .claim("roles", java.util.List.of(account.getRole().name()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new AuthTokenResponse(token, "Bearer", expiresAt, account.getId(), account.getEmail(),
                account.getRole().name());
    }
}
