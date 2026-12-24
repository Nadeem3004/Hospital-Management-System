package com.hospital.patient.service;

import java.util.List;
import java.util.UUID;

import com.hospital.patient.dto.request.CreatePatientInsuranceRequest;
import com.hospital.patient.dto.response.PatientInsuranceResponse;

public interface PatientInsuranceService {
    PatientInsuranceResponse create(UUID patientId, CreatePatientInsuranceRequest request,
                                    String actorEmail, boolean staff);
    List<PatientInsuranceResponse> getByPatientId(UUID patientId, String actorEmail, boolean staff);
}
