package com.hospital.auth.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        UUID userId,
        String email,
        String role) {
}
