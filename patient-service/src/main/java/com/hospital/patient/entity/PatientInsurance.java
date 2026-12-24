package com.hospital.patient.entity;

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
@Table(name = "patient_insurances")
public class PatientInsurance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false, length = 150)
    private String provider;

    @Column(nullable = false, length = 100)
    private String policyNumber;

    @Column(nullable = false)
    private LocalDate expirationDate;

    protected PatientInsurance() {
    }

    public PatientInsurance(Patient patient, String provider, String policyNumber, LocalDate expirationDate) {
        this.patient = patient;
        this.provider = provider;
        this.policyNumber = policyNumber;
        this.expirationDate = expirationDate;
    }

    public UUID getId() { return id; }
    public String getProvider() { return provider; }
    public String getPolicyNumber() { return policyNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public UUID getPatientId() { return patient.getId(); }
}
