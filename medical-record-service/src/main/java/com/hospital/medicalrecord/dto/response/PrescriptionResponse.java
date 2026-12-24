package com.hospital.medicalrecord.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PrescriptionResponse(UUID id, UUID recordId, LocalDate prescriptionDate, String instructions,
                                   List<PrescriptionMedicineResponse> medicines) {
}
