package com.hospital.medicalrecord.dto.client;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(UUID id, UUID patientId, UUID doctorId, LocalDateTime appointmentDateTime,
                                  String appointmentReason, String status) {
}
