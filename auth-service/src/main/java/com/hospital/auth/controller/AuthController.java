package com.hospital.auth.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.auth.dto.request.LoginRequest;
import com.hospital.auth.dto.request.RegisterRequest;
import com.hospital.auth.dto.request.CreateStaffAccountRequest;
import com.hospital.auth.dto.response.AuthTokenResponse;
import com.hospital.auth.dto.response.UserResponse;
import com.hospital.auth.entity.UserAccount;
import com.hospital.auth.service.AuthService;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthTokenResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createStaffAccount(@Valid @RequestBody CreateStaffAccountRequest request) {
        UserAccount user = authService.createStaffAccount(request.email(), request.password(), request.role());
        return new UserResponse(user.getId(), user.getEmail(), user.getRole().name());
    }
}
