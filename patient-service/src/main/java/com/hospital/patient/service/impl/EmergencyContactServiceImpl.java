package com.hospital.patient.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.patient.dto.request.CreateEmergencyContactRequest;
import com.hospital.patient.dto.response.EmergencyContactResponse;
import com.hospital.patient.entity.EmergencyContact;
import com.hospital.patient.repository.EmergencyContactRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.patient.service.EmergencyContactService;
import com.hospital.patient.service.PatientService;

@Service
@Transactional
public class EmergencyContactServiceImpl implements EmergencyContactService {
    private final PatientRepository patientRepository;
    private final EmergencyContactRepository contactRepository;
    private final PatientService patientService;

    public EmergencyContactServiceImpl(PatientRepository patientRepository,
                                       EmergencyContactRepository contactRepository,
                                       PatientService patientService) {
        this.patientRepository = patientRepository;
        this.contactRepository = contactRepository;
        this.patientService = patientService;
    }

    @Override
    public EmergencyContactResponse create(UUID patientId, CreateEmergencyContactRequest request,
                                           String actorEmail, boolean staff) {
        patientService.getById(patientId, actorEmail, staff);
        var patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        var contact = contactRepository.save(new EmergencyContact(patient, request.name().trim(),
                request.relationship().trim(), request.phoneNumber().trim()));
        return toResponse(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmergencyContactResponse> getByPatientId(UUID patientId, String actorEmail, boolean staff) {
        patientService.getById(patientId, actorEmail, staff);
        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return contactRepository.findAllByPatient_Id(patientId).stream().map(this::toResponse).toList();
    }

    private EmergencyContactResponse toResponse(EmergencyContact contact) {
        return new EmergencyContactResponse(contact.getId(), contact.getPatientId(), contact.getName(),
                contact.getRelationship(), contact.getPhoneNumber());
    }
}
