package com.hospital.medicalrecord.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.medicalrecord.entity.MedicalRecord;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {
    Optional<MedicalRecord> findByAppointmentId(UUID appointmentId);
    List<MedicalRecord> findAllByPatientIdOrderByRecordedAtDesc(UUID patientId);
}
