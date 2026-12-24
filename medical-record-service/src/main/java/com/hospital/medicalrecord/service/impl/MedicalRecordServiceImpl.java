package com.hospital.medicalrecord.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.medicalrecord.client.AppointmentClient;
import com.hospital.medicalrecord.client.DoctorClient;
import com.hospital.medicalrecord.client.PatientClient;
import com.hospital.medicalrecord.dto.client.AppointmentResponse;
import com.hospital.medicalrecord.dto.request.CreateMedicalRecordRequest;
import com.hospital.medicalrecord.dto.response.MedicalRecordResponse;
import com.hospital.medicalrecord.entity.MedicalRecord;
import com.hospital.medicalrecord.repository.MedicalRecordRepository;
import com.hospital.medicalrecord.service.MedicalRecordService;

@Service
@Transactional
public class MedicalRecordServiceImpl implements MedicalRecordService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentClient appointmentClient;
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;

    public MedicalRecordServiceImpl(MedicalRecordRepository medicalRecordRepository,
                                    AppointmentClient appointmentClient,
                                    PatientClient patientClient,
                                    DoctorClient doctorClient) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.appointmentClient = appointmentClient;
        this.patientClient = patientClient;
        this.doctorClient = doctorClient;
    }

    @Override
    public MedicalRecordResponse create(CreateMedicalRecordRequest request, String authorization,
                                        String actorEmail, boolean doctor) {
        AppointmentResponse appointment = appointmentClient.getAppointment(request.appointmentId(), authorization);
        if (!"COMPLETED".equals(appointment.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A medical record can only be created for a completed appointment");
        }
        if (doctor && !doctorClient.getByEmail(actorEmail, authorization).id().equals(appointment.doctorId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Doctors can only record notes for their own appointments");
        }
        if (medicalRecordRepository.findByAppointmentId(request.appointmentId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A medical record already exists for this appointment");
        }
        MedicalRecord record = medicalRecordRepository.save(new MedicalRecord(appointment.id(), appointment.patientId(),
                appointment.doctorId(), request.diagnosis().trim(), request.treatmentNotes().trim()));
        return toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecordResponse getById(UUID id, String authorization, String actorEmail,
                                         boolean patient, boolean doctor) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));
        verifyRecordAccess(record, authorization, actorEmail, patient, doctor);
        return toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getByPatient(UUID patientId, String authorization, String actorEmail,
                                                    boolean patient, boolean doctor) {
        patientClient.getPatient(patientId, authorization);
        List<MedicalRecord> records = medicalRecordRepository.findAllByPatientIdOrderByRecordedAtDesc(patientId);
        if (doctor) {
            UUID doctorId = doctorClient.getByEmail(actorEmail, authorization).id();
            records = records.stream().filter(record -> record.getDoctorId().equals(doctorId)).toList();
        }
        return records.stream().map(this::toResponse).toList();
    }

    private void verifyRecordAccess(MedicalRecord record, String authorization, String actorEmail,
                                    boolean patient, boolean doctor) {
        if (patient) {
            patientClient.getPatient(record.getPatientId(), authorization);
        }
        if (doctor && !doctorClient.getByEmail(actorEmail, authorization).id().equals(record.getDoctorId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctors can only access their own medical records");
        }
    }

    private MedicalRecordResponse toResponse(MedicalRecord record) {
        return new MedicalRecordResponse(record.getId(), record.getAppointmentId(), record.getPatientId(),
                record.getDoctorId(), record.getDiagnosis(), record.getTreatmentNotes(), record.getRecordedAt());
    }
}
