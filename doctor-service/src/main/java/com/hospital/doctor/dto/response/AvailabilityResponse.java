package com.hospital.doctor.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvailabilityResponse(UUID id, UUID doctorId, LocalDateTime startsAt, LocalDateTime endsAt,
                                   boolean reserved) {
}
