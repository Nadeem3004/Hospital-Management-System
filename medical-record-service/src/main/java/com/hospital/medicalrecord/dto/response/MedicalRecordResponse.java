package com.hospital.medicalrecord.dto.response;

import java.time.Instant;
import java.util.UUID;

public record MedicalRecordResponse(UUID id, UUID appointmentId, UUID patientId, UUID doctorId, String diagnosis,
                                    String treatmentNotes, Instant recordedAt) {
}
