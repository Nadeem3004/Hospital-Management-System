package com.hospital.medicalrecord.controller;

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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.medicalrecord.dto.request.CreatePrescriptionRequest;
import com.hospital.medicalrecord.dto.response.PrescriptionResponse;
import com.hospital.medicalrecord.service.PrescriptionService;

@RestController
@RequestMapping("/api/medical-records/{recordId}/prescriptions")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public PrescriptionResponse create(@PathVariable("recordId") UUID recordId,
                                       @Valid @RequestBody CreatePrescriptionRequest request,
                                       @RequestHeader("Authorization") String authorization,
                                       Authentication authentication) {
        return prescriptionService.create(recordId, request, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_DOCTOR"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public List<PrescriptionResponse> getByRecord(@PathVariable("recordId") UUID recordId,
                                                  @RequestHeader("Authorization") String authorization,
                                                  Authentication authentication) {
        return prescriptionService.getByRecord(recordId, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_PATIENT"), hasRole(authentication, "ROLE_DOCTOR"));
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}
