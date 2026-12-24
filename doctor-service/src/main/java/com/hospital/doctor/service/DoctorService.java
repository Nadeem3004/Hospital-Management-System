package com.hospital.doctor.service;

import java.util.List;
import java.util.UUID;

import com.hospital.doctor.dto.request.CreateDoctorRequest;
import com.hospital.doctor.dto.response.DoctorResponse;

public interface DoctorService {
    DoctorResponse create(CreateDoctorRequest request);
    DoctorResponse getById(UUID id);
    DoctorResponse getByEmail(String email);
    List<DoctorResponse> getAll();
}
