package com.health.healthsem.discharge.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.health.healthsem.discharge.DischargeReportRepository;

/**
 * Comprueba que el perfil {@code fhir} registra la implementacion FHIR y
 * desactiva la implementacion en memoria, sin ambiguedad de beans.
 */
@SpringBootTest
@ActiveProfiles("fhir")
class FhirProfileWiringTest {

    @Autowired
    private DischargeReportRepository repository;

    @Test
    void usesFhirRepositoryWhenProfileIsActive() {
        assertThat(repository).isInstanceOf(FhirDischargeReportRepository.class);
    }
}
