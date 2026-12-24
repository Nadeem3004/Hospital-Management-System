package com.hospital.patient.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record CreatePatientRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Past LocalDate dateOfBirth,
        @NotBlank @Size(max = 30) String gender,
        @NotBlank @Size(max = 30) String phoneNumber,
        @NotBlank @Email @Size(max = 254) String email) {
}
