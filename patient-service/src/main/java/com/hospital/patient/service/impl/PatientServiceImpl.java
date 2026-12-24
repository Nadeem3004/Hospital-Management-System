package com.hospital.patient.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.patient.dto.request.CreatePatientRequest;
import com.hospital.patient.dto.response.PatientResponse;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.patient.service.PatientService;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public PatientResponse create(CreatePatientRequest request, String actorEmail, boolean staff) {
        String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
        if (!staff && !email.equalsIgnoreCase(actorEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Patients can only create their own profile");
        }
        if (patientRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A patient profile already exists for this email");
        }
        Patient patient = patientRepository.save(new Patient(
                request.name().trim(),
                request.dateOfBirth(),
                request.gender().trim(),
                request.phoneNumber().trim(),
                email));
        return toResponse(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getById(UUID id, String actorEmail, boolean staff) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        if (!staff && !patient.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own patient profile");
        }
        return toResponse(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getByEmail(String email) {
        return patientRepository.findByEmailIgnoreCase(email)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> getAll() {
        return patientRepository.findAll().stream().map(this::toResponse).toList();
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getName(), patient.getDateOfBirth(),
                patient.getGender(), patient.getPhoneNumber(), patient.getEmail());
    }
}
