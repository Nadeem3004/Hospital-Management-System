package com.hospital.patient.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.patient.entity.PatientInsurance;

public interface PatientInsuranceRepository extends JpaRepository<PatientInsurance, UUID> {
    List<PatientInsurance> findAllByPatient_Id(UUID patientId);
}
