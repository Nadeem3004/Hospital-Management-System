package com.hospital.medicalrecord.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.hospital.medicalrecord.dto.client.AppointmentResponse;

@FeignClient(name = "appointment-service")
public interface AppointmentClient {
    @GetMapping("/api/appointments/{id}")
    AppointmentResponse getAppointment(@PathVariable("id") UUID id,
                                        @RequestHeader("Authorization") String authorization);
}
