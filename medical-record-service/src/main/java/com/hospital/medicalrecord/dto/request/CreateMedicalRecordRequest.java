package com.hospital.medicalrecord.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMedicalRecordRequest(
        @NotNull UUID appointmentId,
        @NotBlank @Size(max = 2000) String diagnosis,
        @NotBlank @Size(max = 5000) String treatmentNotes) {
}
