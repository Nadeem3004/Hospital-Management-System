package com.hospital.medicalrecord.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.medicalrecord.entity.PrescriptionMedicine;

public interface PrescriptionMedicineRepository extends JpaRepository<PrescriptionMedicine, UUID> {
    List<PrescriptionMedicine> findAllByPrescriptionIdOrderByMedicineNameAsc(UUID prescriptionId);
}
