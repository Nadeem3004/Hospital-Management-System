package com.hospital.appointment.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.appointment.dto.request.ChangeAppointmentStatusRequest;
import com.hospital.appointment.dto.request.CreateAppointmentRequest;
import com.hospital.appointment.dto.response.AppointmentHistoryResponse;
import com.hospital.appointment.dto.response.AppointmentResponse;
import com.hospital.appointment.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public AppointmentResponse create(@Valid @RequestBody CreateAppointmentRequest request,
                                      @RequestHeader("Authorization") String authorization) {
        return appointmentService.create(request, authorization);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public AppointmentResponse getById(@PathVariable("id") UUID id,
                                       @RequestHeader("Authorization") String authorization,
                                       Authentication authentication) {
        return appointmentService.getById(id, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_PATIENT"), hasRole(authentication, "ROLE_DOCTOR"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public List<AppointmentResponse> getAppointments(
            @RequestParam(value = "patientId", required = false) UUID patientId,
            @RequestParam(value = "doctorId", required = false) UUID doctorId,
            @RequestHeader("Authorization") String authorization,
            Authentication authentication) {
        boolean patient = hasRole(authentication, "ROLE_PATIENT");
        boolean doctor = hasRole(authentication, "ROLE_DOCTOR");
        if (patient && (patientId == null || doctorId != null)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Patients can only view their own appointments");
        }
        if (doctor && (doctorId == null || patientId != null)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Doctors can only view their own appointments");
        }
        if (patientId != null && doctorId == null) {
            return appointmentService.getForPatient(patientId, authorization);
        }
        if (doctorId != null && patientId == null) {
            return appointmentService.getForDoctor(doctorId, authorization, authentication.getName(), doctor);
        }
        throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Provide exactly one of patientId or doctorId");
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public AppointmentResponse changeStatus(@PathVariable("id") UUID id,
                                            @Valid @RequestBody ChangeAppointmentStatusRequest request,
                                            @RequestHeader("Authorization") String authorization,
                                            Authentication authentication) {
        return appointmentService.changeStatus(id, request, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_DOCTOR"));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public List<AppointmentHistoryResponse> getHistory(@PathVariable("id") UUID id,
                                                       @RequestHeader("Authorization") String authorization,
                                                       Authentication authentication) {
        return appointmentService.getHistory(id, authorization, authentication.getName(),
                hasRole(authentication, "ROLE_PATIENT"), hasRole(authentication, "ROLE_DOCTOR"));
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}
