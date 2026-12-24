package com.hospital.patient.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.patient.dto.request.CreatePatientInsuranceRequest;
import com.hospital.patient.dto.response.PatientInsuranceResponse;
import com.hospital.patient.service.PatientInsuranceService;

@RestController
@RequestMapping("/api/patients/{patientId}/insurances")
public class PatientInsuranceController {
    private final PatientInsuranceService insuranceService;

    public PatientInsuranceController(PatientInsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public PatientInsuranceResponse create(@PathVariable("patientId") UUID patientId,
                                           @Valid @RequestBody CreatePatientInsuranceRequest request,
                                           Authentication authentication) {
        return insuranceService.create(patientId, request, authentication.getName(), isStaff(authentication));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public List<PatientInsuranceResponse> getByPatientId(@PathVariable("patientId") UUID patientId,
                                                          Authentication authentication) {
        return insuranceService.getByPatientId(patientId, authentication.getName(), isStaff(authentication));
    }

    private boolean isStaff(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_RECEPTIONIST")
                        || authority.getAuthority().equals("ROLE_DOCTOR"));
    }
}
