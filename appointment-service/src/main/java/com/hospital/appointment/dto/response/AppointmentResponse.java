package com.hospital.appointment.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.hospital.appointment.entity.AppointmentStatus;

public record AppointmentResponse(UUID id, UUID patientId, UUID doctorId, LocalDateTime appointmentDateTime,
                                  String appointmentReason, AppointmentStatus status) {
}
