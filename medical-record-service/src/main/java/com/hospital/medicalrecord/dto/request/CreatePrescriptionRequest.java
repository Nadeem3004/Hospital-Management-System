package com.hospital.medicalrecord.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record CreatePrescriptionRequest(
        @NotNull @PastOrPresent LocalDate prescriptionDate,
        @Size(max = 2000) String instructions,
        @NotEmpty List<@Valid CreatePrescriptionMedicineRequest> medicines) {
}
