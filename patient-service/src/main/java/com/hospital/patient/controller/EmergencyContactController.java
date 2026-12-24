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

import com.hospital.patient.dto.request.CreateEmergencyContactRequest;
import com.hospital.patient.dto.response.EmergencyContactResponse;
import com.hospital.patient.service.EmergencyContactService;

@RestController
@RequestMapping("/api/patients/{patientId}/emergency-contacts")
public class EmergencyContactController {
    private final EmergencyContactService emergencyContactService;

    public EmergencyContactController(EmergencyContactService emergencyContactService) {
        this.emergencyContactService = emergencyContactService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public EmergencyContactResponse create(@PathVariable("patientId") UUID patientId,
                                          @Valid @RequestBody CreateEmergencyContactRequest request,
                                          Authentication authentication) {
        return emergencyContactService.create(patientId, request, authentication.getName(),
                isStaff(authentication));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public List<EmergencyContactResponse> getByPatientId(@PathVariable("patientId") UUID patientId,
                                                         Authentication authentication) {
        return emergencyContactService.getByPatientId(patientId, authentication.getName(), isStaff(authentication));
    }

    private boolean isStaff(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_RECEPTIONIST")
                        || authority.getAuthority().equals("ROLE_DOCTOR"));
    }
}
