package com.hospital.patient.service;

import java.util.List;
import java.util.UUID;

import com.hospital.patient.dto.request.CreatePatientRequest;
import com.hospital.patient.dto.response.PatientResponse;

public interface PatientService {
    PatientResponse create(CreatePatientRequest request, String actorEmail, boolean staff);
    PatientResponse getById(UUID id, String actorEmail, boolean staff);
    PatientResponse getByEmail(String email);
    List<PatientResponse> getAll();
}
