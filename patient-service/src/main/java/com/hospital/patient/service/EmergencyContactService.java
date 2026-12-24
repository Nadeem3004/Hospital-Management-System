package com.hospital.patient.service;

import java.util.List;
import java.util.UUID;

import com.hospital.patient.dto.request.CreateEmergencyContactRequest;
import com.hospital.patient.dto.response.EmergencyContactResponse;

public interface EmergencyContactService {
    EmergencyContactResponse create(UUID patientId, CreateEmergencyContactRequest request,
                                    String actorEmail, boolean staff);
    List<EmergencyContactResponse> getByPatientId(UUID patientId, String actorEmail, boolean staff);
}
