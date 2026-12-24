package com.hospital.medicalrecord.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID appointmentId;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private UUID doctorId;

    @Column(nullable = false, length = 2000)
    private String diagnosis;

    @Column(nullable = false, length = 5000)
    private String treatmentNotes;

    @Column(nullable = false, updatable = false)
    private Instant recordedAt;

    protected MedicalRecord() {
    }

    public MedicalRecord(UUID appointmentId, UUID patientId, UUID doctorId, String diagnosis, String treatmentNotes) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
        this.treatmentNotes = treatmentNotes;
    }

    @PrePersist
    void onCreate() {
        recordedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAppointmentId() { return appointmentId; }
    public UUID getPatientId() { return patientId; }
    public UUID getDoctorId() { return doctorId; }
    public String getDiagnosis() { return diagnosis; }
    public String getTreatmentNotes() { return treatmentNotes; }
    public Instant getRecordedAt() { return recordedAt; }
}
