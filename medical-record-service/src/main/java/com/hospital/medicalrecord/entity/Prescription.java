package com.hospital.medicalrecord.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "prescriptions")
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "record_id", nullable = false)
    private MedicalRecord medicalRecord;

    @Column(nullable = false)
    private LocalDate prescriptionDate;

    @Column(length = 2000)
    private String instructions;

    protected Prescription() {
    }

    public Prescription(MedicalRecord medicalRecord, LocalDate prescriptionDate, String instructions) {
        this.medicalRecord = medicalRecord;
        this.prescriptionDate = prescriptionDate;
        this.instructions = instructions;
    }

    public UUID getId() { return id; }
    public UUID getRecordId() { return medicalRecord.getId(); }
    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public String getInstructions() { return instructions; }
}
