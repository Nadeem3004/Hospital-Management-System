package com.hospital.patient.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.patient.dto.request.CreatePatientInsuranceRequest;
import com.hospital.patient.dto.response.PatientInsuranceResponse;
import com.hospital.patient.entity.PatientInsurance;
import com.hospital.patient.repository.PatientInsuranceRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.patient.service.PatientInsuranceService;
import com.hospital.patient.service.PatientService;

@Service
@Transactional
public class PatientInsuranceServiceImpl implements PatientInsuranceService {
    private final PatientRepository patientRepository;
    private final PatientInsuranceRepository insuranceRepository;
    private final PatientService patientService;

    public PatientInsuranceServiceImpl(PatientRepository patientRepository,
                                       PatientInsuranceRepository insuranceRepository,
                                       PatientService patientService) {
        this.patientRepository = patientRepository;
        this.insuranceRepository = insuranceRepository;
        this.patientService = patientService;
    }

    @Override
    public PatientInsuranceResponse create(UUID patientId, CreatePatientInsuranceRequest request,
                                           String actorEmail, boolean staff) {
        patientService.getById(patientId, actorEmail, staff);
        var patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        var insurance = insuranceRepository.save(new PatientInsurance(patient, request.provider().trim(),
                request.policyNumber().trim(), request.expirationDate()));
        return toResponse(insurance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientInsuranceResponse> getByPatientId(UUID patientId, String actorEmail, boolean staff) {
        patientService.getById(patientId, actorEmail, staff);
        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return insuranceRepository.findAllByPatient_Id(patientId).stream().map(this::toResponse).toList();
    }

    private PatientInsuranceResponse toResponse(PatientInsurance insurance) {
        return new PatientInsuranceResponse(insurance.getId(), insurance.getPatientId(), insurance.getProvider(),
                insurance.getPolicyNumber(), insurance.getExpirationDate());
    }
}
