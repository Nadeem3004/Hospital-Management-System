package com.hospital.doctor.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.hospital.doctor.dto.request.CreateAvailabilityRequest;
import com.hospital.doctor.dto.request.ReserveAvailabilityRequest;
import com.hospital.doctor.dto.response.AvailabilityResponse;

public interface AvailabilityService {
    AvailabilityResponse create(CreateAvailabilityRequest request);
    List<AvailabilityResponse> getForDoctorOnDate(UUID doctorId, LocalDate date);
    AvailabilityResponse reserve(ReserveAvailabilityRequest request);
    void release(ReserveAvailabilityRequest request);
}
