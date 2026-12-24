package com.hospital.appointment.dto.client;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvailabilityResponse(UUID id, UUID doctorId, LocalDateTime startsAt, LocalDateTime endsAt,
                                   boolean reserved) {
}
