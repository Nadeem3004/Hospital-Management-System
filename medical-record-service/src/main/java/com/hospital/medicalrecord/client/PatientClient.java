package com.hospital.medicalrecord.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.hospital.medicalrecord.dto.client.PatientResponse;

@FeignClient(name = "patient-service")
public interface PatientClient {
    @GetMapping("/api/patients/{id}")
    PatientResponse getPatient(@PathVariable("id") UUID id,
                               @RequestHeader("Authorization") String authorization);
}
