package com.hospital.patient.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePatientInsuranceRequest(
        @NotBlank @Size(max = 150) String provider,
        @NotBlank @Size(max = 100) String policyNumber,
        @NotNull @Future LocalDate expirationDate) {
}
