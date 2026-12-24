package com.hospital.appointment.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "appointment_history")
public class AppointmentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(length = 500)
    private String remarks;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected AppointmentHistory() {
    }

    public AppointmentHistory(Appointment appointment, String status, String remarks) {
        this.appointment = appointment;
        this.status = status;
        this.remarks = remarks;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAppointmentId() { return appointment.getId(); }
    public String getStatus() { return status; }
    public String getRemarks() { return remarks; }
    public Instant getCreatedAt() { return createdAt; }
}
