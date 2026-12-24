package com.hospital.doctor.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.doctor.entity.DoctorAvailability;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {
    List<DoctorAvailability> findAllByDoctor_IdAndStartsAtGreaterThanEqualAndStartsAtLessThan(
            UUID doctorId, LocalDateTime from, LocalDateTime until);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from DoctorAvailability a where a.doctor.id = :doctorId and a.startsAt = :startsAt")
    Optional<DoctorAvailability> findSlotForUpdate(@Param("doctorId") UUID doctorId,
                                                   @Param("startsAt") LocalDateTime startsAt);
}
