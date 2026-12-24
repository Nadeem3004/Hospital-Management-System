package com.hospital.doctor.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.doctor.entity.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
    java.util.Optional<Doctor> findByEmailIgnoreCase(String email);
}
