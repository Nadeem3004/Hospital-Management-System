package com.hospital.appointment.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AppointmentHistoryResponse(UUID id, UUID appointmentId, String status, String remarks,
                                         Instant createdAt) {
}
