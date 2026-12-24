package com.hospital.medicalrecord.dto.client;

import java.util.UUID;

public record DoctorResponse(UUID id, String name, String specialization, String phoneNumber, String email,
                             UUID departmentId, String departmentName) {
}
