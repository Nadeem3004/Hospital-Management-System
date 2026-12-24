package com.hospital.doctor.service;

import java.util.List;

import com.hospital.doctor.dto.request.CreateDepartmentRequest;
import com.hospital.doctor.dto.response.DepartmentResponse;

public interface DepartmentService {
    DepartmentResponse create(CreateDepartmentRequest request);
    List<DepartmentResponse> getAll();
}
