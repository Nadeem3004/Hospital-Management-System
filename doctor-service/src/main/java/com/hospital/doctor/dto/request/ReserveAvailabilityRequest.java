package com.hospital.doctor.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ReserveAvailabilityRequest(@NotNull UUID doctorId, @NotNull LocalDateTime startsAt) {
}
