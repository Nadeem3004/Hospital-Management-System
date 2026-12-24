package com.hospital.appointment.dto.request;

import com.hospital.appointment.entity.AppointmentStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeAppointmentStatusRequest(
        @NotNull AppointmentStatus status,
        @Size(max = 500) String remarks) {
}
