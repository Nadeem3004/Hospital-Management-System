package com.hospital.doctor.entity;

import java.time.LocalDateTime;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(name = "doctor_availability",
        uniqueConstraints = @UniqueConstraint(name = "uk_doctor_slot_start", columnNames = {"doctor_id", "starts_at"}))
public class DoctorAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(nullable = false)
    private boolean reserved;

    @Version
    private long version;

    protected DoctorAvailability() {
    }

    public DoctorAvailability(Doctor doctor, LocalDateTime startsAt, LocalDateTime endsAt) {
        this.doctor = doctor;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public void reserve() {
        if (reserved) {
            throw new IllegalStateException("This time slot is already reserved");
        }
        reserved = true;
    }

    public void release() {
        reserved = false;
    }

    public UUID getId() { return id; }
    public UUID getDoctorId() { return doctor.getId(); }
    public LocalDateTime getStartsAt() { return startsAt; }
    public LocalDateTime getEndsAt() { return endsAt; }
    public boolean isReserved() { return reserved; }
}
