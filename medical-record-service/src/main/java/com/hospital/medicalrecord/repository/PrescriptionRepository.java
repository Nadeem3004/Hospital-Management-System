package com.hospital.medicalrecord.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.medicalrecord.entity.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    List<Prescription> findAllByMedicalRecordIdOrderByPrescriptionDateDesc(UUID recordId);
}
