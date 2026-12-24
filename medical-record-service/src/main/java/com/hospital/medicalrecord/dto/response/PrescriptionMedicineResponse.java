package com.hospital.medicalrecord.dto.response;

import java.util.UUID;

public record PrescriptionMedicineResponse(UUID id, String medicineName, String dosage, String frequency,
                                           int durationDays) {
}
