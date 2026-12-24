package com.hospital.medicalrecord.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePrescriptionMedicineRequest(
        @NotBlank @Size(max = 200) String medicineName,
        @NotBlank @Size(max = 200) String dosage,
        @NotBlank @Size(max = 200) String frequency,
        @Min(1) int durationDays) {
}
