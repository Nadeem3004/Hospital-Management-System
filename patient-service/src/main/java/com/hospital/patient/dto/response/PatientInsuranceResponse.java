package com.hospital.patient.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record PatientInsuranceResponse(UUID id, UUID patientId, String provider, String policyNumber,
                                       LocalDate expirationDate) {
}
