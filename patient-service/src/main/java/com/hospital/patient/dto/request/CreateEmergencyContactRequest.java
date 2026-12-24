package com.hospital.patient.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEmergencyContactRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 80) String relationship,
        @NotBlank @Size(max = 30) String phoneNumber) {
}
