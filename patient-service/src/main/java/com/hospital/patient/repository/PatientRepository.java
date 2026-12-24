package com.hospital.patient.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.patient.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    java.util.Optional<Patient> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
