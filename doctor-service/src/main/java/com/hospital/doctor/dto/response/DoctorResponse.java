package com.hospital.doctor.dto.response;

import java.util.UUID;

public record DoctorResponse(UUID id, String name, String specialization, String phoneNumber, String email,
                             UUID departmentId, String departmentName) {
}
