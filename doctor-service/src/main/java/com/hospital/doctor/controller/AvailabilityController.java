package com.hospital.doctor.controller;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.doctor.dto.request.CreateAvailabilityRequest;
import com.hospital.doctor.dto.request.ReserveAvailabilityRequest;
import com.hospital.doctor.dto.response.AvailabilityResponse;
import com.hospital.doctor.service.AvailabilityService;

@Validated
@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {
    private final AvailabilityService availabilityService;
    private final byte[] internalServiceKey;

    public AvailabilityController(AvailabilityService availabilityService,
                                  @Value("${security.internal.service-key}") String internalServiceKey) {
        this.availabilityService = availabilityService;
        this.internalServiceKey = internalServiceKey.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public List<AvailabilityResponse> getForDoctor(
            @RequestParam("doctorId") @NotNull UUID doctorId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return availabilityService.getForDoctorOnDate(doctorId, date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN', 'RECEPTIONIST')")
    public AvailabilityResponse create(@Valid @RequestBody CreateAvailabilityRequest request) {
        return availabilityService.create(request);
    }

    @PostMapping("/reserve")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public AvailabilityResponse reserve(@Valid @RequestBody ReserveAvailabilityRequest request,
                                        @RequestHeader("X-Service-Key") String serviceKey) {
        validateServiceKey(serviceKey);
        return availabilityService.reserve(request);
    }

    @PostMapping("/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public void release(@Valid @RequestBody ReserveAvailabilityRequest request,
                        @RequestHeader("X-Service-Key") String serviceKey) {
        validateServiceKey(serviceKey);
        availabilityService.release(request);
    }

    private void validateServiceKey(String providedKey) {
        if (!MessageDigest.isEqual(internalServiceKey, providedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Internal service authentication failed");
        }
    }
}
