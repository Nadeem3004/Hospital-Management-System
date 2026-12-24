package com.hospital.appointment.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findAllByPatientIdOrderByAppointmentDateTimeDesc(UUID patientId);
    List<Appointment> findAllByDoctorIdOrderByAppointmentDateTimeDesc(UUID doctorId);
}
