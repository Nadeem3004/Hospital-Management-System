package com.hospital.medicalrecord.service;

import java.util.List;
import java.util.UUID;

import com.hospital.medicalrecord.dto.request.CreatePrescriptionRequest;
import com.hospital.medicalrecord.dto.response.PrescriptionResponse;

public interface PrescriptionService {
    PrescriptionResponse create(UUID recordId, CreatePrescriptionRequest request,
                                String authorization, String actorEmail, boolean doctor);
    List<PrescriptionResponse> getByRecord(UUID recordId, String authorization, String actorEmail,
                                           boolean patient, boolean doctor);
}
