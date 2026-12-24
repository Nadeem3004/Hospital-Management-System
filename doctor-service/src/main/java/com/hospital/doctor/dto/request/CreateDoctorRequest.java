package com.hospital.doctor.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDoctorRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 120) String specialization,
        @NotBlank @Size(max = 30) String phoneNumber,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull UUID departmentId) {
}
