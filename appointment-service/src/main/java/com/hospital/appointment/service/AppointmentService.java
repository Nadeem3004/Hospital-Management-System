package com.hospital.appointment.service;

import java.util.List;
import java.util.UUID;

import com.hospital.appointment.dto.request.ChangeAppointmentStatusRequest;
import com.hospital.appointment.dto.request.CreateAppointmentRequest;
import com.hospital.appointment.dto.response.AppointmentHistoryResponse;
import com.hospital.appointment.dto.response.AppointmentResponse;

public interface AppointmentService {
    AppointmentResponse create(CreateAppointmentRequest request, String authorization);
    AppointmentResponse getById(UUID id, String authorization, String actorEmail,
                                boolean patient, boolean doctor);
    List<AppointmentResponse> getForPatient(UUID patientId, String authorization);
    List<AppointmentResponse> getForDoctor(UUID doctorId, String authorization, String actorEmail,
                                            boolean doctor);
    AppointmentResponse changeStatus(UUID id, ChangeAppointmentStatusRequest request,
                                     String authorization, String actorEmail, boolean doctor);
    List<AppointmentHistoryResponse> getHistory(UUID id, String authorization, String actorEmail,
                                                boolean patient, boolean doctor);
}
