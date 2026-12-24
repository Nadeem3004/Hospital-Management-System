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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.medicalrecord.dto.request.CreateMedicalRecordRequest;
import com.hospital.medicalrecord.dto.response.MedicalRecordResponse;
import com.hospital.medicalrecord.service.MedicalRecordService;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public MedicalRecordResponse create(@Valid @RequestBody CreateMedicalRecordRequest request,
                                        @RequestHeader("Authorization") String authorization,
                                        Authentication authentication) {
        return medicalRecordService.create(request, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_DOCTOR"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public MedicalRecordResponse getById(@PathVariable("id") UUID id,
                                         @RequestHeader("Authorization") String authorization,
                                         Authentication authentication) {
        return medicalRecordService.getById(id, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_PATIENT"), hasRole(authentication, "ROLE_DOCTOR"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public List<MedicalRecordResponse> getByPatient(@RequestParam("patientId") UUID patientId,
                                                    @RequestHeader("Authorization") String authorization,
                                                    Authentication authentication) {
        return medicalRecordService.getByPatient(patientId, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_PATIENT"), hasRole(authentication, "ROLE_DOCTOR"));
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}
