package com.hospital.patient.dto.response;

import java.util.UUID;

public record EmergencyContactResponse(UUID id, UUID patientId, String name, String relationship, String phoneNumber) {
}
