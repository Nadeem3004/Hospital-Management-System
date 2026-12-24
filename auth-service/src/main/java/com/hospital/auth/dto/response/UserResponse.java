package com.hospital.auth.dto.response;

import java.util.UUID;

public record UserResponse(UUID id, String email, String role) {
}
