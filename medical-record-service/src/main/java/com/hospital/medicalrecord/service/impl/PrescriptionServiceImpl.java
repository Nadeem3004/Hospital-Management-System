package com.hospital.medicalrecord.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.medicalrecord.dto.request.CreatePrescriptionMedicineRequest;
import com.hospital.medicalrecord.dto.request.CreatePrescriptionRequest;
import com.hospital.medicalrecord.dto.response.PrescriptionMedicineResponse;
import com.hospital.medicalrecord.dto.response.PrescriptionResponse;
import com.hospital.medicalrecord.entity.Prescription;
import com.hospital.medicalrecord.entity.PrescriptionMedicine;
import com.hospital.medicalrecord.repository.MedicalRecordRepository;
import com.hospital.medicalrecord.repository.PrescriptionMedicineRepository;
import com.hospital.medicalrecord.repository.PrescriptionRepository;
import com.hospital.medicalrecord.service.PrescriptionService;
import com.hospital.medicalrecord.service.MedicalRecordService;

@Service
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionMedicineRepository medicineRepository;
    private final MedicalRecordService medicalRecordService;

    public PrescriptionServiceImpl(MedicalRecordRepository medicalRecordRepository,
                                   PrescriptionRepository prescriptionRepository,
                                   PrescriptionMedicineRepository medicineRepository,
                                   MedicalRecordService medicalRecordService) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
        this.medicalRecordService = medicalRecordService;
    }

    @Override
    public PrescriptionResponse create(UUID recordId, CreatePrescriptionRequest request,
                                       String authorization, String actorEmail, boolean doctor) {
        medicalRecordService.getById(recordId, authorization, actorEmail, false, doctor);
        var record = medicalRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));
        Prescription prescription = prescriptionRepository.save(
                new Prescription(record, request.prescriptionDate(), request.instructions()));
        List<PrescriptionMedicine> medicines = request.medicines().stream()
                .map(item -> new PrescriptionMedicine(prescription, item.medicineName(), item.dosage(),
                        item.frequency(), item.durationDays()))
                .toList();
        medicineRepository.saveAll(medicines);
        return toResponse(prescription, medicines);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getByRecord(UUID recordId, String authorization, String actorEmail,
                                                  boolean patient, boolean doctor) {
        medicalRecordService.getById(recordId, authorization, actorEmail, patient, doctor);
        return prescriptionRepository.findAllByMedicalRecordIdOrderByPrescriptionDateDesc(recordId).stream()
                .map(prescription -> toResponse(prescription,
                        medicineRepository.findAllByPrescriptionIdOrderByMedicineNameAsc(prescription.getId())))
                .toList();
    }

    private PrescriptionResponse toResponse(Prescription prescription, List<PrescriptionMedicine> medicines) {
        List<PrescriptionMedicineResponse> responses = medicines.stream()
                .map(item -> new PrescriptionMedicineResponse(item.getId(), item.getMedicineName(),
                        item.getDosage(), item.getFrequency(), item.getDurationDays()))
                .toList();
        return new PrescriptionResponse(prescription.getId(), prescription.getRecordId(),
                prescription.getPrescriptionDate(), prescription.getInstructions(), responses);
    }
}
