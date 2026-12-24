package com.hospital.patient.entity;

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
@Table(name = "emergency_contacts")
public class EmergencyContact {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String relationship;

    @Column(nullable = false, length = 30)
    private String phoneNumber;

    protected EmergencyContact() {
    }

    public EmergencyContact(Patient patient, String name, String relationship, String phoneNumber) {
        this.patient = patient;
        this.name = name;
        this.relationship = relationship;
        this.phoneNumber = phoneNumber;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getRelationship() { return relationship; }
    public String getPhoneNumber() { return phoneNumber; }
    public UUID getPatientId() { return patient.getId(); }
}
