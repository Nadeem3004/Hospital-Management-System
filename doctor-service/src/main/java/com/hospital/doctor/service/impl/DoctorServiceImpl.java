package com.hospital.doctor.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.doctor.dto.request.CreateDoctorRequest;
import com.hospital.doctor.dto.response.DoctorResponse;
import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DepartmentRepository;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.doctor.service.DoctorService;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository, DepartmentRepository departmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public DoctorResponse create(CreateDoctorRequest request) {
        var department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        Doctor doctor = doctorRepository.save(new Doctor(request.name().trim(), request.specialization().trim(),
                request.phoneNumber().trim(), request.email().trim().toLowerCase(java.util.Locale.ROOT), department));
        return toResponse(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getById(UUID id) {
        return doctorRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getByEmail(String email) {
        return doctorRepository.findByEmailIgnoreCase(email)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> getAll() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(doctor.getId(), doctor.getName(), doctor.getSpecialization(),
                doctor.getPhoneNumber(), doctor.getEmail(), doctor.getDepartmentId(), doctor.getDepartmentName());
    }
}
