package com.hospital.medicalrecord.service;

import java.util.List;
import java.util.UUID;

import com.hospital.medicalrecord.dto.request.CreateMedicalRecordRequest;
import com.hospital.medicalrecord.dto.response.MedicalRecordResponse;

public interface MedicalRecordService {
    MedicalRecordResponse create(CreateMedicalRecordRequest request, String authorization, String actorEmail,
                                 boolean doctor);
    MedicalRecordResponse getById(UUID id, String authorization, String actorEmail,
                                  boolean patient, boolean doctor);
    List<MedicalRecordResponse> getByPatient(UUID patientId, String authorization, String actorEmail,
                                             boolean patient, boolean doctor);
}
