package com.hospital.appointment.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.appointment.client.DoctorClient;
import com.hospital.appointment.client.PatientClient;
import com.hospital.appointment.dto.client.AvailabilityResponse;
import com.hospital.appointment.dto.client.ReserveAvailabilityRequest;
import com.hospital.appointment.dto.request.ChangeAppointmentStatusRequest;
import com.hospital.appointment.dto.request.CreateAppointmentRequest;
import com.hospital.appointment.dto.response.AppointmentHistoryResponse;
import com.hospital.appointment.dto.response.AppointmentResponse;
import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.entity.AppointmentHistory;
import com.hospital.appointment.entity.AppointmentStatus;
import com.hospital.appointment.repository.AppointmentHistoryRepository;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.appointment.service.AppointmentService;

@Service
public class AppointmentServiceImpl implements AppointmentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private final AppointmentRepository appointmentRepository;
    private final AppointmentHistoryRepository historyRepository;
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;
    private final TransactionTemplate transactionTemplate;
    private final String internalServiceKey;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  AppointmentHistoryRepository historyRepository,
                                  PatientClient patientClient,
                                  DoctorClient doctorClient,
                                  PlatformTransactionManager transactionManager,
                                  @Value("${security.internal.service-key}") String internalServiceKey) {
        this.appointmentRepository = appointmentRepository;
        this.historyRepository = historyRepository;
        this.patientClient = patientClient;
        this.doctorClient = doctorClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.internalServiceKey = internalServiceKey;
    }

    @Override
    public AppointmentResponse create(CreateAppointmentRequest request, String authorization) {
        patientClient.getPatient(request.patientId(), authorization);
        ReserveAvailabilityRequest slotRequest =
                new ReserveAvailabilityRequest(request.doctorId(), request.appointmentDateTime());
        AvailabilityResponse slot = doctorClient.reserve(slotRequest, authorization, internalServiceKey);
        try {
            if (!slot.reserved() || !slot.startsAt().equals(request.appointmentDateTime())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor did not reserve the requested time slot");
            }
            return transactionTemplate.execute(status -> {
                Appointment appointment = appointmentRepository.save(new Appointment(request.patientId(),
                        request.doctorId(), request.appointmentDateTime(), request.appointmentReason().trim()));
                historyRepository.save(new AppointmentHistory(
                        appointment, appointment.getStatus().name(), "Appointment booked"));
                return toResponse(appointment);
            });
        } catch (RuntimeException exception) {
            LOGGER.error("Could not persist appointment after reserving doctor slot {}", slot.id(), exception);
            try {
                doctorClient.release(slotRequest, authorization, internalServiceKey);
            } catch (RuntimeException releaseException) {
                exception.addSuppressed(releaseException);
                LOGGER.error("Could not release doctor slot {} after appointment creation failed", slot.id(),
                        releaseException);
            }
            throw exception;
        }
    }

    @Override
    public AppointmentResponse getById(UUID id, String authorization, String actorEmail,
                                        boolean patient, boolean doctor) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        verifyAppointmentAccess(appointment, authorization, actorEmail, patient, doctor);
        return toResponse(appointment);
    }

    @Override
    public List<AppointmentResponse> getForPatient(UUID patientId, String authorization) {
        patientClient.getPatient(patientId, authorization);
        return appointmentRepository.findAllByPatientIdOrderByAppointmentDateTimeDesc(patientId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public List<AppointmentResponse> getForDoctor(UUID doctorId, String authorization, String actorEmail,
                                                  boolean doctor) {
        if (doctor && !doctorClient.getByEmail(actorEmail, authorization).id().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctors can only view their own appointments");
        }
        return appointmentRepository.findAllByDoctorIdOrderByAppointmentDateTimeDesc(doctorId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public AppointmentResponse changeStatus(UUID id, ChangeAppointmentStatusRequest request,
                                            String authorization, String actorEmail, boolean doctor) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (doctor && !doctorClient.getByEmail(actorEmail, authorization).id().equals(existing.getDoctorId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctors can only update their own appointments");
        }
        if (existing.getStatus() != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only booked appointments can be updated");
        }
        if (request.status() == AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment is already booked");
        }
        ReserveAvailabilityRequest slot = new ReserveAvailabilityRequest(
                existing.getDoctorId(), existing.getAppointmentDateTime());
        if (request.status() == AppointmentStatus.CANCELLED) {
            doctorClient.release(slot, authorization, internalServiceKey);
        }
        try {
            return transactionTemplate.execute(status -> {
                Appointment appointment = appointmentRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
                if (appointment.getStatus() != AppointmentStatus.BOOKED) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Only booked appointments can be updated");
                }
                appointment.changeStatus(request.status());
                historyRepository.save(new AppointmentHistory(appointment, request.status().name(), request.remarks()));
                return toResponse(appointment);
            });
        } catch (RuntimeException exception) {
            if (request.status() == AppointmentStatus.CANCELLED) {
                try {
                    doctorClient.reserve(slot, authorization, internalServiceKey);
                } catch (RuntimeException reserveException) {
                    exception.addSuppressed(reserveException);
                    LOGGER.error("Could not restore doctor slot after cancellation update failed for appointment {}",
                            id, reserveException);
                }
            }
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentHistoryResponse> getHistory(UUID id, String authorization, String actorEmail,
                                                        boolean patient, boolean doctor) {
        getById(id, authorization, actorEmail, patient, doctor);
        return historyRepository.findAllByAppointment_IdOrderByCreatedAtAsc(id).stream()
                .map(item -> new AppointmentHistoryResponse(item.getId(), item.getAppointmentId(),
                        item.getStatus(), item.getRemarks(), item.getCreatedAt()))
                .toList();
    }

    private void verifyAppointmentAccess(Appointment appointment, String authorization, String actorEmail,
                                         boolean patient, boolean doctor) {
        if (patient) {
            patientClient.getPatient(appointment.getPatientId(), authorization);
        }
        if (doctor && !doctorClient.getByEmail(actorEmail, authorization).id().equals(appointment.getDoctorId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctors can only access their own appointments");
        }
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getPatientId(), appointment.getDoctorId(),
                appointment.getAppointmentDateTime(), appointment.getAppointmentReason(), appointment.getStatus());
    }
}
