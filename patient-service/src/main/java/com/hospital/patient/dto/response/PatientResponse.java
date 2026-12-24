package com.hospital.patient.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record PatientResponse(
        UUID id, String name, LocalDate dateOfBirth, String gender, String phoneNumber, String email) {
}
