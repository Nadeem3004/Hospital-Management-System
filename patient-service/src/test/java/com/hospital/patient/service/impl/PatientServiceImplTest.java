package com.hospital.patient.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;

class PatientServiceImplTest {
    @Test
    void patientCannotReadAnotherPatientsProfile() {
        PatientRepository repository = org.mockito.Mockito.mock(PatientRepository.class);
        PatientServiceImpl service = new PatientServiceImpl(repository);
        UUID patientId = UUID.randomUUID();
        Patient patient = new Patient("Patient One", LocalDate.of(1990, 1, 1),
                "Other", "5550100", "one@example.com");
        ReflectionTestUtils.setField(patient, "id", patientId);
        when(repository.findById(patientId)).thenReturn(Optional.of(patient));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getById(patientId, "someone-else@example.com", false));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
