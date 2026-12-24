package com.hospital.appointment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hospital.appointment.dto.client.AvailabilityResponse;
import com.hospital.appointment.dto.client.DoctorResponse;
import com.hospital.appointment.dto.client.ReserveAvailabilityRequest;

@FeignClient(name = "doctor-service")
public interface DoctorClient {
    @GetMapping("/api/doctors/by-email")
    DoctorResponse getByEmail(@RequestParam("email") String email,
                              @RequestHeader("Authorization") String authorization);

    @PostMapping("/api/availability/reserve")
    AvailabilityResponse reserve(@RequestBody ReserveAvailabilityRequest request,
                                 @RequestHeader("Authorization") String authorization,
                                 @RequestHeader("X-Service-Key") String serviceKey);

    @PostMapping("/api/availability/release")
    void release(@RequestBody ReserveAvailabilityRequest request,
                 @RequestHeader("Authorization") String authorization,
                 @RequestHeader("X-Service-Key") String serviceKey);
}
