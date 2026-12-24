package com.hospital.appointment.dto.client;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReserveAvailabilityRequest(UUID doctorId, LocalDateTime startsAt) {
}
