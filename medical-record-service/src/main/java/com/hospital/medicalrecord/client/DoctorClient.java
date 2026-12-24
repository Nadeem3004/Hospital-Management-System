package com.hospital.medicalrecord.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.hospital.medicalrecord.dto.client.DoctorResponse;

@FeignClient(name = "doctor-service")
public interface DoctorClient {
    @GetMapping("/api/doctors/by-email")
    DoctorResponse getByEmail(@RequestParam("email") String email,
                              @RequestHeader("Authorization") String authorization);
}
