package com.hospital.doctor.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.doctor.dto.request.CreateAvailabilityRequest;
import com.hospital.doctor.dto.request.ReserveAvailabilityRequest;
import com.hospital.doctor.dto.response.AvailabilityResponse;
import com.hospital.doctor.entity.DoctorAvailability;
import com.hospital.doctor.repository.DoctorAvailabilityRepository;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.doctor.service.AvailabilityService;

@Service
@Transactional
public class AvailabilityServiceImpl implements AvailabilityService {
    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;

    public AvailabilityServiceImpl(DoctorRepository doctorRepository,
                                   DoctorAvailabilityRepository availabilityRepository) {
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Override
    public AvailabilityResponse create(CreateAvailabilityRequest request) {
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Availability end must be after its start");
        }
        var doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        return toResponse(availabilityRepository.save(
                new DoctorAvailability(doctor, request.startsAt(), request.endsAt())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getForDoctorOnDate(UUID doctorId, LocalDate date) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return availabilityRepository.findAllByDoctor_IdAndStartsAtGreaterThanEqualAndStartsAtLessThan(
                        doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream().map(this::toResponse).toList();
    }

    @Override
    public AvailabilityResponse reserve(ReserveAvailabilityRequest request) {
        DoctorAvailability slot = availabilityRepository.findSlotForUpdate(request.doctorId(), request.startsAt())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Available time slot not found"));
        if (slot.isReserved()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Time slot is already booked");
        }
        slot.reserve();
        return toResponse(availabilityRepository.save(slot));
    }

    @Override
    public void release(ReserveAvailabilityRequest request) {
        availabilityRepository.findSlotForUpdate(request.doctorId(), request.startsAt())
                .ifPresent(slot -> {
                    slot.release();
                    availabilityRepository.save(slot);
                });
    }

    private AvailabilityResponse toResponse(DoctorAvailability slot) {
        return new AvailabilityResponse(slot.getId(), slot.getDoctorId(), slot.getStartsAt(),
                slot.getEndsAt(), slot.isReserved());
    }
}
